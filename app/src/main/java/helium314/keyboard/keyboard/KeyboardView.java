/*
 * Copyright (C) 2010 The Android Open Source Project
 * modified
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */

package helium314.keyboard.keyboard;

import static helium314.keyboard.keyboard.KeyboardTheme.STYLE_RCB_CLASSIC;
import static helium314.keyboard.keyboard.KeyboardTheme.STYLE_ROUNDED;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Align;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.NinePatchDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import helium314.keyboard.keyboard.emoji.EmojiPageKeyboardView;
import helium314.keyboard.keyboard.internal.KeyDrawParams;
import helium314.keyboard.keyboard.internal.KeyVisualAttributes;
import androidx.core.content.ContextCompat;
import helium314.keyboard.keyboard.internal.PopupKeySpec;
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode;
import helium314.keyboard.latin.define.RcbFeatures;
import helium314.keyboard.latin.R;
import helium314.keyboard.latin.common.ColorType;
import helium314.keyboard.latin.common.Colors;
import helium314.keyboard.latin.common.Constants;
import helium314.keyboard.latin.common.StringUtilsKt;
import helium314.keyboard.latin.settings.Settings;
import helium314.keyboard.latin.suggestions.MoreSuggestions;
import helium314.keyboard.latin.suggestions.MoreSuggestionsView;
import helium314.keyboard.latin.utils.TypefaceUtils;

import java.util.HashSet;

/** A view that renders a virtual {@link Keyboard}. */
// todo: this ThemeStyle-dependent stuff really should not be in here!
public class KeyboardView extends View {
    // XML attributes
    private final KeyVisualAttributes mKeyVisualAttributes;
    // Default keyLabelFlags from {@link KeyboardTheme}.
    // Currently only "alignHintLabelToBottom" is supported.
    private final int mDefaultKeyLabelFlags;
    private final float mKeyHintLetterPadding;
    private final String mKeyPopupHintLetter;
    private final float mKeyPopupHintLetterPadding;
    private final float mKeyShiftedLetterHintPadding;
    private final float mKeyTextShadowRadius;
    private final float mVerticalCorrection;
    private final Drawable mKeyBackground;
    private final Drawable mFunctionalKeyBackground;
    private final Drawable mActionKeyBackground;
    private final Drawable mSpacebarBackground;
    private final float mSpacebarIconWidthRatio;
    private final Rect mKeyBackgroundPadding = new Rect();
    private static final float KET_TEXT_SHADOW_RADIUS_DISABLED = -1.0f;
    private final Colors mColors;
    /** RCBBoard: RCB Classic shows capital letters on the letter keys at all times, like BlackBerry 10 */
    private final boolean mUppercaseLetterLabels;
    private final java.util.HashMap<String, String> mUppercaseLabelCache = new java.util.HashMap<>();
    /** RCBBoard: main keyboard in RCB Classic style, keys are sized in BlackBerry Z30 proportions, see FretKeyDrawable */
    private final boolean mFretGeometry;
    /** RCBBoard: Mechanical style, keys are drawn by MechanicalKeyDrawable and lit by this */
    @Nullable private MechanicalLighting mMechanicalLighting;
    /** RCBBoard Retro style: the Mechanical keycaps without light, with coloured globe, comma, period and enter keys */
    private final boolean mRetro;
    /** RCBBoard Soft Keys and Clear Keys, null in other styles */
    @Nullable private final SoftStyle mSoft;
    @Nullable private final Drawable mRetroGlobeBackground;
    @Nullable private final Drawable mRetroPunctuationBackground;
    @NonNull private final MechanicalKeycaps mMechanicalKeycaps;
    private boolean mLightingFrameScheduled;
    private final Runnable mLightingFrame = () -> {
        mLightingFrameScheduled = false;
        invalidateAllKeys();
    };
    /** RCBBoard: draws the BlackBerry 10 style predicted words of the Fret style, null for other styles and views */
    @Nullable private final FretPredictionRenderer mFretPredictionRenderer;
    /** RCBBoard: grey long-press hints of the Fret style, microphone on period and "hide keyboard" on space */
    @Nullable private final Drawable mFretMicHint;
    @Nullable private final Drawable mFretHideHint;
    private float mKeyScaleForText;
    protected float mFontSizeMultiplier;
    protected float mHintFontSizeMultiplier;

    // The maximum key label width in the proportion to the key width.
    private static final float MAX_LABEL_RATIO = 0.90f;

    // Main keyboard
    // TODO: Consider having a dummy keyboard object to make this @NonNull
    @Nullable
    private Keyboard mKeyboard;
    @NonNull
    private final KeyDrawParams mKeyDrawParams = new KeyDrawParams();

    // Drawing
    /** True if all keys should be drawn */
    private boolean mInvalidateAllKeys;
    /** The keys that should be drawn */
    private final HashSet<Key> mInvalidatedKeys = new HashSet<>();
    /** The working rectangle for clipping */
    private final Rect mClipRect = new Rect();
    /** The keyboard bitmap buffer for faster updates */
    private Bitmap mOffscreenBuffer;
    /** Flag for whether the key hints should be displayed */
    private boolean mShowsHints;
    /** Scale for downscaling icons and fixed size backgrounds if keyboard height is set below 80% */
    private float mIconScaleFactor;
    /** The canvas for the above mutable keyboard bitmap */
    @NonNull
    private final Canvas mOffscreenCanvas = new Canvas();
    @NonNull
    private final Paint mPaint = new Paint();
    private final Paint.FontMetrics mFontMetrics = new Paint.FontMetrics();

    public KeyboardView(final Context context, final AttributeSet attrs) {
        this(context, attrs, R.attr.keyboardViewStyle);
    }

    public KeyboardView(final Context context, final AttributeSet attrs, final int defStyle) {
        super(context, attrs, defStyle);
        mColors = Settings.getValues().mColors;
        final boolean rcbClassic = STYLE_RCB_CLASSIC.equals(mColors.getThemeStyle());
        // only Fret always shows capitals; Mechanical shows lower case and capitals with shift, like other keyboards
        mUppercaseLetterLabels = rcbClassic;

        final TypedArray keyboardViewAttr = context.obtainStyledAttributes(attrs,
                R.styleable.KeyboardView, defStyle, R.style.KeyboardView);
        mFretGeometry = rcbClassic && this instanceof MainKeyboardView;
        mFretPredictionRenderer = RcbFeatures.FRET_PREDICTIONS_ENABLED && mFretGeometry ? new FretPredictionRenderer() : null;
        mFretMicHint = mFretGeometry ? ContextCompat.getDrawable(context, R.drawable.ic_rcb_classic_hint_mic) : null;
        mFretHideHint = mFretGeometry ? ContextCompat.getDrawable(context, R.drawable.ic_rcb_classic_hint_hide) : null;
        mSoft = this instanceof MainKeyboardView ? SoftStyle.of(mColors.getThemeStyle()) : null;
        mRetro = KeyboardTheme.STYLE_RETRO.equals(mColors.getThemeStyle()) && this instanceof MainKeyboardView;
        // Retro gets lighting that is always off (see MechanicalLighting.create), so it draws the same keycaps
        mMechanicalLighting = (mRetro || KeyboardTheme.STYLE_MECHANICAL.equals(mColors.getThemeStyle())) && this instanceof MainKeyboardView
                ? MechanicalLighting.create(context) : null;
        final boolean pressAnimation = Settings.getValues().mMechanicalKeypressAnimation;
        mRetroGlobeBackground = mRetro ? new RetroKeyDrawable(getResources(), RetroCap.ORANGE) : null;
        mRetroPunctuationBackground = mRetro ? new RetroKeyDrawable(getResources(), RetroCap.RED) : null;
        mMechanicalKeycaps = MechanicalKeycaps.current(context);
        if (mFretGeometry) // light tiles for letters, space, comma and period, dark for the other functional keys
            mKeyBackground = new FretKeyDrawable(false);
        else if (mSoft != null)
            mKeyBackground = new SoftKeyDrawable(getResources(), mSoft, mColors.get(ColorType.KEY_BACKGROUND));
        else if (mRetro)
            mKeyBackground = new RetroKeyDrawable(getResources(), RetroCap.WHITE);
        else if (mMechanicalLighting != null)
            mKeyBackground = new MechanicalKeyDrawable(getResources(), MechanicalKeyDrawable.Kind.LETTER, pressAnimation, mMechanicalKeycaps);
        else if (this instanceof MoreSuggestionsView)
            mKeyBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.MORE_SUGGESTIONS_WORD_BACKGROUND);
        else if (this instanceof PopupKeysKeyboardView)
            mKeyBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.POPUP_KEYS_BACKGROUND);
        else
            mKeyBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.KEY_BACKGROUND);
        mKeyBackground.getPadding(mKeyBackgroundPadding);
        if (mFretGeometry) {
            mFunctionalKeyBackground = new FretKeyDrawable(true);
            mSpacebarBackground = new FretKeyDrawable(false);
        } else if (mSoft != null) {
            mFunctionalKeyBackground = new SoftKeyDrawable(getResources(), mSoft, mColors.get(ColorType.FUNCTIONAL_KEY_BACKGROUND));
            mSpacebarBackground = new SoftKeyDrawable(getResources(), mSoft, mColors.get(ColorType.KEY_BACKGROUND));
        } else if (mRetro) {
            mFunctionalKeyBackground = new RetroKeyDrawable(getResources(), RetroCap.SLATE);
            mSpacebarBackground = new RetroKeyDrawable(getResources(), RetroCap.WHITE);
        } else if (mMechanicalLighting != null) {
            mFunctionalKeyBackground = new MechanicalKeyDrawable(getResources(), MechanicalKeyDrawable.Kind.FUNCTIONAL, pressAnimation, mMechanicalKeycaps);
            mSpacebarBackground = new MechanicalKeyDrawable(getResources(), MechanicalKeyDrawable.Kind.LETTER, pressAnimation, mMechanicalKeycaps);
        } else {
            mFunctionalKeyBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.FUNCTIONAL_KEY_BACKGROUND);
            mSpacebarBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.SPACE_BAR_BACKGROUND);
        }
        if (mFretGeometry)
            mActionKeyBackground = new FretKeyDrawable(true);
        else if (mSoft != null)
            mActionKeyBackground = new SoftKeyDrawable(getResources(), mSoft, softColors().getActionKey());
        else if (mRetro)
            mActionKeyBackground = new RetroKeyDrawable(getResources(), RetroCap.BLUE);
        else if (mMechanicalLighting != null)
            mActionKeyBackground = new MechanicalKeyDrawable(getResources(), MechanicalKeyDrawable.Kind.FUNCTIONAL, pressAnimation, mMechanicalKeycaps);
        else if (this instanceof PopupKeysKeyboardView)
            mActionKeyBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.ACTION_KEY_POPUP_KEYS_BACKGROUND);
        else
            mActionKeyBackground = mColors.selectAndColorDrawable(keyboardViewAttr, ColorType.ACTION_KEY_BACKGROUND);

        mSpacebarIconWidthRatio = keyboardViewAttr.getFloat(
                R.styleable.KeyboardView_spacebarIconWidthRatio, 1.0f);
        mKeyHintLetterPadding = keyboardViewAttr.getDimension(
                R.styleable.KeyboardView_keyHintLetterPadding, 0.0f);
        mKeyPopupHintLetter = Settings.getValues().mShowsPopupHints
                ? keyboardViewAttr.getString(R.styleable.KeyboardView_keyPopupHintLetter)
                : "";
        mKeyPopupHintLetterPadding = keyboardViewAttr.getDimension(
                R.styleable.KeyboardView_keyPopupHintLetterPadding, 0.0f);
        mKeyShiftedLetterHintPadding = keyboardViewAttr.getDimension(
                R.styleable.KeyboardView_keyShiftedLetterHintPadding, 0.0f);
        mKeyTextShadowRadius = keyboardViewAttr.getFloat(
                R.styleable.KeyboardView_keyTextShadowRadius, KET_TEXT_SHADOW_RADIUS_DISABLED);
        mVerticalCorrection = keyboardViewAttr.getDimension(
                R.styleable.KeyboardView_verticalCorrection, 0.0f);
        keyboardViewAttr.recycle();

        final TypedArray keyAttr = context.obtainStyledAttributes(attrs,
                R.styleable.Keyboard_Key, defStyle, R.style.KeyboardView);
        mDefaultKeyLabelFlags = keyAttr.getInt(R.styleable.Keyboard_Key_keyLabelFlags, 0);
        mKeyVisualAttributes = KeyVisualAttributes.newInstance(keyAttr);
        keyAttr.recycle();

        mPaint.setAntiAlias(true);
        setFitsSystemWindows(true);
    }

    @Nullable
    public KeyVisualAttributes getKeyVisualAttribute() {
        return mKeyVisualAttributes;
    }

    private static void blendAlpha(@NonNull final Paint paint, final int alpha) {
        final int color = paint.getColor();
        paint.setARGB((paint.getAlpha() * alpha) / Constants.Color.ALPHA_OPAQUE,
                Color.red(color), Color.green(color), Color.blue(color));
    }

    public void setHardwareAcceleratedDrawingEnabled(final boolean enabled) {
        if (!enabled) return;
        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    /**
     * Attaches a keyboard to this view. The keyboard can be switched at any time and the
     * view will re-layout itself to accommodate the keyboard.
     * @see Keyboard
     * @see #getKeyboard()
     * @param keyboard the keyboard to display in this view
     */
    public void setKeyboard(@NonNull final Keyboard keyboard) {
        if (keyboard instanceof MoreSuggestions) {
            mColors.setBackground(this, ColorType.MORE_SUGGESTIONS_BACKGROUND);
        } else if (keyboard instanceof PopupKeysKeyboard) {
            mColors.setBackground(this, ColorType.POPUP_KEYS_BACKGROUND);
        } else if (mFretGeometry) {
            // RCB Classic (Fret): one continuous metal fret above every row, see FretBackgroundDrawable
            setBackground(new FretBackgroundDrawable(getResources(), getRowTops(keyboard)));
        } else {
            // actual background color/drawable is applied to main_keyboard_frame
            setBackgroundColor(Color.TRANSPARENT);
        }

        mKeyboard = keyboard;
        mUppercaseLabelCache.clear(); // the locale may have changed
        mKeyScaleForText = (float) Math.sqrt(1 / Settings.getValues().mKeyboardHeightScale);
        int scale = Math.min(2 * keyboard.mMostCommonKeyWidth, keyboard.mMostCommonKeyHeight - keyboard.mVerticalGap);
        int scaledKeySize = (int) (scale * mKeyScaleForText);
        mKeyDrawParams.updateParams(scaledKeySize, mKeyVisualAttributes);
        mKeyDrawParams.updateParams(scaledKeySize, keyboard.mKeyVisualAttributes);
        invalidateAllKeys();
        requestLayout();
        mFontSizeMultiplier = mKeyboard.mId.getElement().isEmojiLayout()
                // In the case of EmojiKeyFit, the size of emojis is taken care of by the size of the keys
                ? (Settings.getValues().mEmojiKeyFit ? 1 : Settings.getValues().mFontSizeMultiplierEmoji)
                : Settings.getValues().mFontSizeMultiplier;
        mHintFontSizeMultiplier = Settings.getValues().mHintFontSizeMultiplier;
    }

    /**
     * Returns the current keyboard being displayed by this view.
     * @return the currently attached keyboard
     * @see #setKeyboard(Keyboard)
     */
    @Nullable
    public Keyboard getKeyboard() {
        return mKeyboard;
    }

    protected float getVerticalCorrection() {
        return mVerticalCorrection;
    }

    @NonNull
    protected KeyDrawParams getKeyDrawParams() {
        return mKeyDrawParams;
    }

    protected void updateKeyDrawParams(final int keyHeight) {
        mKeyDrawParams.updateParams(keyHeight, mKeyVisualAttributes);
    }

    @Override
    protected void onMeasure(final int widthMeasureSpec, final int heightMeasureSpec) {
        final Keyboard keyboard = getKeyboard();
        if (keyboard == null) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }
        // The main keyboard expands to the entire this {@link KeyboardView}.
        final int width = keyboard.mOccupiedWidth + getPaddingLeft() + getPaddingRight();
        final int height = keyboard.mOccupiedHeight + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(@NonNull final Canvas canvas) {
        super.onDraw(canvas);
        if (canvas.isHardwareAccelerated()) {
            onDrawKeyboard(canvas);
            if (mFretGeometry) drawFretPredictions(canvas);
            return;
        }

        final boolean bufferNeedsUpdates = mInvalidateAllKeys || !mInvalidatedKeys.isEmpty();
        if (bufferNeedsUpdates || mOffscreenBuffer == null) {
            if (maybeAllocateOffscreenBuffer()) {
                mInvalidateAllKeys = true;
                // TODO: Stop using the offscreen canvas even when in software rendering
                mOffscreenCanvas.setBitmap(mOffscreenBuffer);
            }
            onDrawKeyboard(mOffscreenCanvas);
        }
        canvas.drawBitmap(mOffscreenBuffer, 0.0f, 0.0f, null);
        if (mFretGeometry) drawFretPredictions(canvas);
    }

    /** RCB Classic: BlackBerry 10 style predicted words, see {@link FretPredictionRenderer} */
    private void drawFretPredictions(@NonNull final Canvas canvas) {
        final Keyboard keyboard = getKeyboard();
        if (mFretPredictionRenderer == null || keyboard == null) return;
        mFretPredictionRenderer.draw(canvas, keyboard, getWidth(), getPaddingLeft(), getPaddingTop());
    }

    /** RCB Classic: where the flicked [word] is drawn, for its fly-up animation; it is hidden here meanwhile */
    @Nullable
    protected FretPredictionRenderer.Snapshot takeFretPredictionSnapshot(@NonNull final String word) {
        final Keyboard keyboard = getKeyboard();
        if (mFretPredictionRenderer == null || keyboard == null) return null;
        final FretPredictionRenderer.Snapshot snapshot = mFretPredictionRenderer.takeSnapshot(word, keyboard.mMostCommonKeyHeight);
        if (snapshot != null) invalidate();
        return snapshot;
    }

    private boolean maybeAllocateOffscreenBuffer() {
        final int width = getWidth();
        final int height = getHeight();
        if (width == 0 || height == 0) {
            return false;
        }
        if (mOffscreenBuffer != null && mOffscreenBuffer.getWidth() == width
                && mOffscreenBuffer.getHeight() == height) {
            return false;
        }
        freeOffscreenBuffer();
        mOffscreenBuffer = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        return true;
    }

    private void freeOffscreenBuffer() {
        mOffscreenCanvas.setBitmap(null);
        mOffscreenCanvas.setMatrix(null);
        if (mOffscreenBuffer != null) {
            mOffscreenBuffer.recycle();
            mOffscreenBuffer = null;
        }
    }

    private static final Typeface MECHANICAL_TYPEFACE = Typeface.create("sans-serif-condensed", Typeface.BOLD);
    protected static final float MECHANICAL_LETTER_SPACING = 0.04f;
    protected static final float MECHANICAL_LABEL_SCALE = 0.85f;
    /** Retro: the caps are bigger (no room for light below them), so the letters are a little bigger too */
    private static final float RETRO_LABEL_SCALE = 0.95f;
    /** keycap styles: capital letters are drawn this much smaller than lower case ones */
    private static final float CAPITAL_LABEL_SCALE = 0.85f;

    /** colours of the current soft style, day or night like mColors */
    private SoftColors softColors() {
        final SoftColors night = mSoft.colors(true);
        return night.getBoard() == mColors.get(ColorType.MAIN_BACKGROUND) ? night : mSoft.colors(false);
    }

    protected boolean isSoftStyle() {
        return mSoft != null;
    }

    /** RCBBoard Mechanical: typeface for all labels (letters, numbers, symbols, space bar), null to keep the normal one */
    @Nullable
    protected Typeface mechanicalTypeface() {
        return mMechanicalLighting != null && !mRetro && KeyboardTypeface.customTypeface() == null ? MECHANICAL_TYPEFACE : null;
    }

    /** time of the frame being drawn, the same for all keys of a frame */
    private long mLightingTime;
    /** Mechanical: colour of the key's lettering, lit by the light under it like a backlit keycap (0 = not lit) */
    private int mMechanicalLegendColor;
    /** Mechanical: vertical centre of the keycap's top surface in the key being drawn (0 = not used) */
    private float mMechanicalContentCenterY;
    /** Mechanical: how far the keycap's top surface is inside the key on the right and at the top, for the hints */
    private float mMechanicalHintInsetX, mMechanicalHintInsetY;

    private void onDrawKeyboard(@NonNull final Canvas canvas) {
        if (mMechanicalLighting != null) {
            mLightingTime = SystemClock.uptimeMillis();
            // animated light: draw again on the next display frame, only while this view is drawn at all
            if (!mLightingFrameScheduled && mMechanicalLighting.needsFrames(mLightingTime)) {
                mLightingFrameScheduled = true;
                postOnAnimation(mLightingFrame);
            }
            if (mMechanicalFrameListener != null)
                mMechanicalFrameListener.onMechanicalFrame(mMechanicalLighting, mLightingTime, this);
        }
        final Keyboard keyboard = getKeyboard();
        if (keyboard == null) {
            return;
        }

        // RCB Classic: BlackBerry 10 keys carry only their letter, long-press popups still work
        mShowsHints = Settings.getValues().mShowsHints && !STYLE_RCB_CLASSIC.equals(mColors.getThemeStyle());
        final float scale = Settings.getValues().mKeyboardHeightScale;
        mIconScaleFactor = scale < 0.8f ? scale + 0.2f : 1f;
        final Paint paint = mPaint;
        final Drawable background = getBackground();
        // Calculate clip region and set.
        final boolean drawAllKeys = mInvalidateAllKeys || mInvalidatedKeys.isEmpty();
        final boolean isHardwareAccelerated = canvas.isHardwareAccelerated();
        // TODO: Confirm if it's really required to draw all keys when hardware acceleration is on.
        if (drawAllKeys || isHardwareAccelerated) {
            if (!isHardwareAccelerated && background != null) {
                // Need to draw keyboard background on {@link #mOffscreenBuffer}.
                canvas.drawColor(Color.BLACK, PorterDuff.Mode.CLEAR);
                background.draw(canvas);
            }
            // Draw all keys.
            for (final Key key : keyboard.getSortedKeys()) {
                onDrawKey(key, canvas, paint);
            }
        } else {
            for (final Key key : mInvalidatedKeys) {
                if (!keyboard.hasKey(key)) {
                    continue;
                }
                if (background != null) {
                    // Need to redraw key's background on {@link #mOffscreenBuffer}.
                    final int x = key.getX() + getPaddingLeft();
                    final int y = key.getY() + getPaddingTop();
                    mClipRect.set(x, y, x + key.getWidth(), y + key.getHeight());
                    canvas.save();
                    canvas.clipRect(mClipRect);
                    canvas.drawColor(Color.BLACK, PorterDuff.Mode.CLEAR);
                    background.draw(canvas);
                    canvas.restore();
                }
                onDrawKey(key, canvas, paint);
            }
        }

        mInvalidatedKeys.clear();
        mInvalidateAllKeys = false;
    }

    private void onDrawKey(@NonNull final Key key, @NonNull final Canvas canvas,
            @NonNull final Paint paint) {
        final int keyDrawX = key.getDrawX() + getPaddingLeft();
        final int keyDrawY = key.getY() + getPaddingTop();
        canvas.translate(keyDrawX, keyDrawY);

        final KeyVisualAttributes attr = key.getVisualAttributes();
        // don't use the raw key height, linear font scaling with height is too extreme
        final KeyDrawParams params = mKeyDrawParams.mayCloneAndUpdateParams((int) (key.getHeight() * mKeyScaleForText), attr);
        params.mAnimAlpha = Constants.Color.ALPHA_OPAQUE;

        float pressOffset = 0f;
        if (!key.isSpacer()) {
            // RCB Classic: comma and period have the light letter tile, like on the BlackBerry Z30
            final boolean lightFunctional = (mFretGeometry || mSoft != null) && (key.getCode() == ',' || key.getCode() == '.');
            Drawable background = key.selectBackgroundDrawable(mKeyBackground,
                    lightFunctional ? mKeyBackground : mFunctionalKeyBackground, mSpacebarBackground, mActionKeyBackground);
            // Retro: the globe key is orange, comma and period are red
            if (mRetro && key.getCode() == KeyCode.LANGUAGE_SWITCH) background = mRetroGlobeBackground;
            else if (mRetro && (key.getCode() == ',' || key.getCode() == '.')) background = mRetroPunctuationBackground;
            // RCBBoard Mechanical: each key is lit with the preset's colour at its centre, labels move down with a pressed cap
            if (background instanceof Keycap cap && mMechanicalLighting != null) {
                final int light = mMechanicalLighting.lightAt(key.getX() + key.getWidth() / 2f, key.getY() + key.getHeight() / 2f,
                        mKeyboard.mOccupiedWidth, mKeyboard.mOccupiedHeight, mLightingTime, cap.isDown());
                cap.setLight(light);
                mMechanicalLegendColor = mMechanicalLighting.getRgbLettering() ? mMechanicalKeycaps.legendColor(light) : 0;
            }
            onDrawKeyBackground(key, canvas, background);
            if (mSoft != null) {
                mMechanicalHintInsetX = key.getDrawWidth() * SoftStyle.HINT_INSET_X;
                mMechanicalHintInsetY = key.getHeight() * SoftStyle.HINT_INSET_Y;
            }
            if (background instanceof Keycap cap && mMechanicalLighting != null) {
                // read after drawing: both depend on the key size, which drawing sets
                mMechanicalContentCenterY = cap.getFaceCenterY();
                mMechanicalHintInsetX = cap.getFaceRightInset();
                mMechanicalHintInsetY = cap.getFaceTopInset();
                pressOffset = cap.isDown() ? cap.getPressTravel() : 0f;
            }
        }
        canvas.translate(0, pressOffset);
        onDrawKeyTopVisuals(key, canvas, paint, params);
        canvas.translate(0, -pressOffset);
        mMechanicalLegendColor = 0;
        mMechanicalContentCenterY = 0f;
        mMechanicalHintInsetX = 0f;
        mMechanicalHintInsetY = 0f;

        canvas.translate(-keyDrawX, -keyDrawY);
    }

    // Draw key background.
    protected void onDrawKeyBackground(@NonNull final Key key, @NonNull final Canvas canvas,
            @NonNull final Drawable background) {
        final int keyWidth = key.getDrawWidth();
        final int keyHeight = key.getHeight();
        final int bgWidth, bgHeight, bgX, bgY;
        if (key.needsToKeepBackgroundAspectRatio(mDefaultKeyLabelFlags)
                // HACK: To disable expanding normal/functional key background.
                && !key.hasCustomActionLabel()) {
            bgWidth = (int) (background.getIntrinsicWidth() * mIconScaleFactor);
            bgHeight = (int) (background.getIntrinsicHeight() * mIconScaleFactor);
            bgX = (keyWidth - bgWidth) / 2;
            bgY = (keyHeight - bgHeight) / 2;
        } else {
            final Rect padding = mKeyBackgroundPadding;
            bgWidth = keyWidth + padding.left + padding.right;
            bgHeight = keyHeight + padding.top + padding.bottom;
            bgY = -padding.top;
            bgX = -padding.left;
        }
        background.setBounds(0, 0, bgWidth, bgHeight);
        canvas.translate(bgX, bgY);
        background.draw(canvas);
        canvas.translate(-bgX, -bgY);
    }

    // Draw key top visuals.
    protected void onDrawKeyTopVisuals(@NonNull final Key key, @NonNull final Canvas canvas,
            @NonNull final Paint paint, @NonNull final KeyDrawParams params) {
        final int keyWidth = key.getDrawWidth();
        final int keyHeight = key.getHeight();
        final float centerX = keyWidth * 0.5f;
        // RCB Classic: letters and icons sit 3/117 of the row above the centre of the tile below the fret
        // Mechanical: centred on the keycap's top surface (above the lit lower wall), so letters like g and y fit
        final float centerY = mMechanicalContentCenterY > 0f ? mMechanicalContentCenterY
                : keyHeight * (mFretGeometry ? FretKeyDrawable.CONTENT_CENTER : 0.5f);

        // Draw key label.
        final Keyboard keyboard = getKeyboard();
        final Drawable icon = (keyboard == null) ? null
                : key.getIcon(keyboard.mIconsSet, params.mAnimAlpha);
        float labelX = centerX;
        float labelBaseline = centerY;
        final String label = getDisplayLabel(key, keyboard);
        if (label != null) {
            // RCBBoard Mechanical: bold condensed gaming lettering, unless the user chose their own font
            final Typeface gaming = mechanicalTypeface();
            paint.setTypeface(KeyboardTypeface.resolve(label, gaming != null ? gaming : key.selectTypeface(params)));
            paint.setLetterSpacing(gaming != null ? MECHANICAL_LETTER_SPACING : 0f);
            // Mechanical: slightly smaller letters, so they sit on the keycap's top surface like real legends
            // keycap styles: capital letters (shift) a little smaller, so they sit on the cap like the lower case ones
            final boolean capital = mMechanicalLighting != null && label.length() == 1 && Character.isUpperCase(label.charAt(0));
            final float labelScale = (mSoft != null ? mSoft.labelScale(label) : mRetro ? RETRO_LABEL_SCALE : mMechanicalLighting != null ? MECHANICAL_LABEL_SCALE : 1f)
                    * (capital ? CAPITAL_LABEL_SCALE : 1f);
            paint.setTextSize(key.selectTextSize(params) * mFontSizeMultiplier * labelScale);
            final float labelCharHeight = TypefaceUtils.getReferenceCharHeight(paint);
            final float labelCharWidth = TypefaceUtils.getReferenceCharWidth(paint);

            // Vertical label text alignment.
            labelBaseline = centerY + labelCharHeight / 2.0f;

            // Horizontal label text alignment
            if (key.isAlignLabelOffCenter() && mShowsHints) {
                // The label is placed off center of the key. Currently used only on "phone number" layout
                // to have letter hints shown nicely. We don't want to align it off center if hints are off.
                // use a non-negative number to avoid label starting left of the letter for high keyboard scale on holo phone layout
                labelX = Math.max(0f, centerX + params.mLabelOffCenterRatio * labelCharWidth);
                paint.setTextAlign(Align.LEFT);
            } else {
                labelX = centerX;
                paint.setTextAlign(Align.CENTER);
            }
            if (key.needsAutoXScale()) {
                final int width;
                if (key.needsToKeepBackgroundAspectRatio(mDefaultKeyLabelFlags)) {
                    // make sure the text stays inside bounds of background drawable
                    Drawable bg = key.selectBackgroundDrawable(mKeyBackground, mFunctionalKeyBackground, mSpacebarBackground, mActionKeyBackground);
                    width = Math.min(bg.getBounds().bottom, bg.getBounds().right);
                } else width = keyWidth;
                final float ratio = Math.min(1.0f, (width * MAX_LABEL_RATIO) / TypefaceUtils.getStringWidth(label, paint));
                if (key.needsAutoScale()) {
                    final float autoSize = paint.getTextSize() * ratio;
                    paint.setTextSize(autoSize);
                } else {
                    paint.setTextScaleX(ratio);
                }
            }

            if (key.isEnabled()) {
                if (StringUtilsKt.isEmoji(label))
                    paint.setColor(key.selectTextColor(params) | 0xFF000000); // ignore alpha for emojis (though actually color isn't applied anyway and we could just set white)
                else if (key.hasActionKeyBackground())
                    paint.setColor(mColors.get(ColorType.ACTION_KEY_ICON));
                else if (this instanceof EmojiPageKeyboardView)
                    paint.setColor(mColors.get(ColorType.EMOJI_KEY_TEXT));
                else if (this instanceof PopupKeysKeyboardView)
                    paint.setColor(mColors.get(ColorType.POPUP_KEY_TEXT));
                else if (mMechanicalLegendColor != 0)
                    paint.setColor(mMechanicalLegendColor);
                else
                    paint.setColor(key.selectTextColor(params));
                // Set a drop shadow for the text if the shadow radius is positive value.
                if (mKeyTextShadowRadius > 0.0f) {
                    paint.setShadowLayer(mKeyTextShadowRadius, 0.0f, 0.0f, params.mTextShadowColor);
                } else {
                    paint.clearShadowLayer();
                }
            } else {
                // Make label invisible
                paint.setColor(Color.TRANSPARENT);
                paint.clearShadowLayer();
            }
            blendAlpha(paint, params.mAnimAlpha);
            canvas.drawText(label, 0, label.length(), labelX, labelBaseline, paint);
            // Turn off drop shadow and reset x-scale.
            paint.clearShadowLayer();
            paint.setTextScaleX(1.0f);
        }

        // Draw hint label.
        String hintLabel = key.getHintLabel();
        Drawable hintIcon = (keyboard == null || !mShowsHints || hintLabel != null) ? null
                        : key.getHintIcon(keyboard.mIconsSet, params.mAnimAlpha);
        if (hintLabel != null && mShowsHints) {
            paint.setTextSize(key.selectHintTextSize(params) * mHintFontSizeMultiplier * (mSoft != null ? SoftStyle.HINT_SCALE : 1f));
            paint.setColor(key.selectHintTextColor(params));
            paint.setTypeface(KeyboardTypeface.resolve(hintLabel, mSoft != null ? Typeface.DEFAULT : Typeface.DEFAULT_BOLD));
            blendAlpha(paint, params.mAnimAlpha);
            final float labelCharHeight = TypefaceUtils.getReferenceCharHeight(paint);
            final float labelCharWidth = TypefaceUtils.getReferenceCharWidth(paint);
            final boolean isFunctionalKeyAndRoundedStyle = mColors.getThemeStyle().equals(STYLE_ROUNDED) && key.hasFunctionalBackground();
            final float hintX;
            float hintBaseline;
            if (key.hasHintLabel()) {
                // The hint label is placed just right of the key label. Used mainly on
                // "phone number" layout.
                hintX = labelX + params.mHintLabelOffCenterRatio * labelCharWidth;
                if (key.isAlignHintLabelToBottom(mDefaultKeyLabelFlags)) {
                    hintBaseline = labelBaseline;
                } else {
                    hintBaseline = centerY + labelCharHeight / 2.0f;
                }
                paint.setTextAlign(Align.LEFT);
                // shrink hint label before it's off the key
                // looks bad, but still better than the alternative
                final float ratio = Math.min(1.0f, (keyWidth - hintX) * 0.95f / TypefaceUtils.getStringWidth(hintLabel, paint));
                final float autoSize = paint.getTextSize() * ratio;
                paint.setTextSize(autoSize);
            } else if (key.hasShiftedLetterHint()) {
                // The hint label is placed at top-right corner of the key. Used mainly on tablet.
                hintX = keyWidth - mKeyShiftedLetterHintPadding - labelCharWidth / 2.0f;
                paint.getFontMetrics(mFontMetrics);
                hintBaseline = -mFontMetrics.top;
                paint.setTextAlign(Align.CENTER);
            } else { // key.hasHintLetter()
                // The hint letter is placed at top-right corner of the key. Used mainly on phone.
                final float hintDigitWidth = TypefaceUtils.getReferenceDigitWidth(paint);
                final float hintLabelWidth = TypefaceUtils.getStringWidth(hintLabel, paint);
                hintBaseline = -paint.ascent();
                // Mechanical and Retro: on the keycap's top surface, not on its side wall
                hintX = isFunctionalKeyAndRoundedStyle
                        ? keyWidth - hintBaseline
                        : keyWidth - mMechanicalHintInsetX - mKeyHintLetterPadding - Math.max(hintDigitWidth, hintLabelWidth) / 2.0f;
                // and a little below its upper edge, like a printed legend
                if (mMechanicalHintInsetY > 0f) hintBaseline += mMechanicalHintInsetY + mKeyHintLetterPadding * 0.6f;
                paint.setTextAlign(Align.CENTER);
            }
            final float adjustmentY = isFunctionalKeyAndRoundedStyle
                    ? hintBaseline * 0.5f
                    : params.mHintLabelVerticalAdjustment * labelCharHeight;
            canvas.drawText(hintLabel, 0, hintLabel.length(), hintX, hintBaseline + adjustmentY, paint);
        } else if (hintIcon != null) {
            int iconSize = (int) (key.selectHintTextSize(params) * mHintFontSizeMultiplier);
            boolean isFunctionalKeyAndRoundedStyle = mColors.getThemeStyle().equals(STYLE_ROUNDED) && (key.hasFunctionalBackground() || key.hasActionKeyBackground());
            float hintX, hintBaseline;
            if (key.hasHintLabel()) {
                // The hint icon is placed just right of the key label. Used mainly on "phone number" layout.
                hintX = labelX + params.mHintLabelOffCenterRatio * iconSize;
                hintBaseline = centerY + iconSize / 2.0f;
            } else if (key.hasShiftedLetterHintIcon()) {
                // The hint label is placed at top-right corner of the key. Used mainly on tablet.
                hintX = keyWidth - mKeyShiftedLetterHintPadding - iconSize / 2.0f;
                paint.getFontMetrics(mFontMetrics);
                hintBaseline = -mFontMetrics.top;
            } else { // key.hasHintLetter()
                // The hint letter is placed at top-right corner of the key. Used mainly on phone.
                hintBaseline = mMechanicalHintInsetY;
                hintX = isFunctionalKeyAndRoundedStyle
                        ? keyWidth - iconSize * 1.5f
                        : keyWidth - mMechanicalHintInsetX - mKeyHintLetterPadding - iconSize;
            }
            float adjustmentY = isFunctionalKeyAndRoundedStyle
                                      ? iconSize * 0.5f
                                      : params.mHintLabelVerticalAdjustment * iconSize;
            hintIcon.setColorFilter(key.selectHintTextColor(params), PorterDuff.Mode.MULTIPLY);
            drawIcon(canvas, hintIcon, (int)hintX, (int)(hintBaseline + adjustmentY), iconSize, iconSize);
        } else if (key.getPopupKeys() != null && ! key.hasNoPanelAutoPopupKey()
                        && (key.hasActionKeyBackground() || key.getBackgroundType() == Key.BACKGROUND_TYPE_FUNCTIONAL)) {
            drawKeyPopupHint(key, canvas, paint, params);
        }

        // Draw key icon.
        if (label == null && icon != null) {
            int iconWidth = key.getCode() == Constants.CODE_SPACE && icon instanceof NinePatchDrawable
                ? (int) (keyWidth * mSpacebarIconWidthRatio * mIconScaleFactor)
                : (int) (Math.min(icon.getIntrinsicWidth(), keyWidth) * mIconScaleFactor);
            int iconHeight = (int) (icon.getIntrinsicHeight() * mIconScaleFactor);
            final float fretIconRatio = mFretGeometry ? fretIconHeightRatio(key) : 0f;
            if (fretIconRatio > 0f && icon.getIntrinsicHeight() > 0) {
                // RCB Classic: shift, delete, space and enter icons in the proportions of the BlackBerry Z30
                iconHeight = Math.round(keyHeight * fretIconRatio);
                iconWidth = Math.round(iconHeight * (float) icon.getIntrinsicWidth() / icon.getIntrinsicHeight());
            }
            int iconY = key.isAlignIconToBottom()
                ? keyHeight - iconHeight
                : fretIconRatio > 0f || mMechanicalContentCenterY > 0f ? Math.round(centerY - iconHeight / 2f)
                : (keyHeight - iconHeight) / 2; // Align vertically center.
            int iconX = (keyWidth - iconWidth) / 2; // Align horizontally center.
            setKeyIconColor(key, icon, keyboard);
            if (mMechanicalLighting != null && key.hasActionKeyBackground())
                icon.setColorFilter(mRetro ? RetroCap.ACTION_ICON : mMechanicalLighting.accent(), PorterDuff.Mode.SRC_IN); // enter icon lit like the reference
            else if (mSoft != null && key.hasActionKeyBackground())
                icon.setColorFilter(softColors().getActionIcon(), PorterDuff.Mode.SRC_IN);
            else if (mMechanicalLegendColor != 0)
                icon.setColorFilter(mMechanicalLegendColor, PorterDuff.Mode.SRC_IN);
            drawIcon(canvas, icon, iconX, iconY, iconWidth, iconHeight);
        }
        if (mFretGeometry) drawFretLongPressHint(key, canvas);
    }

    /**
     * RCB Classic: the grey hints of the BlackBerry Z30, shown only when the key's long press does that action.
     * Sizes and positions are fractions of the row pitch (117 px on the reference) and of the key width.
     */
    private void drawFretLongPressHint(@NonNull final Key key, @NonNull final Canvas canvas) {
        final int keyHeight = key.getHeight();
        final int keyWidth = key.getDrawWidth();
        if (key.getCode() == '.' && hasPopupCode(key, KeyCode.VOICE_INPUT) && mFretMicHint != null) {
            // microphone 25 x 31 px, 14 px right of the key centre (0.18 of the key width), top 23 px below the row top
            final int h = Math.round(keyHeight * 31f / 117f);
            final int w = Math.round(h * 25f / 31f);
            final int x = Math.round(keyWidth * 0.5f + keyWidth * 0.18f - w / 2f);
            drawIcon(canvas, mFretMicHint, x, Math.round(keyHeight * 23f / 117f), w, h);
        } else if (key.getCode() == Constants.CODE_SPACE && hasPopupCode(key, KeyCode.IME_HIDE_UI) && mFretHideHint != null) {
            // keyboard with arrow 32 x 24 px, right edge 12.5 px inside the key, top 28 px below the row top
            final int h = Math.round(keyHeight * 24f / 117f);
            final int w = Math.round(h * 32f / 24f);
            final int x = Math.round(keyWidth - keyHeight * 12.5f / 117f - w);
            drawIcon(canvas, mFretHideHint, x, Math.round(keyHeight * 28f / 117f), w, h);
        }
    }

    private static boolean hasPopupCode(@NonNull final Key key, final int code) {
        final PopupKeySpec[] popupKeys = key.getPopupKeys();
        return popupKeys != null && popupKeys.length == 1 && popupKeys[0].mCode == code;
    }

    /** RCB Classic icon height as a fraction of the row pitch, measured on the BlackBerry Z30 (117 px pitch), 0 for other icons */
    private static float fretIconHeightRatio(@NonNull final Key key) {
        if (key.hasActionKeyBackground()) return 26f / 117f; // return arrow 30 x 26 px
        switch (key.getCode()) {
            case KeyCode.SHIFT: return 30f / 117f; // 27 x 30 px
            case KeyCode.DELETE: return 30f / 117f; // 34 x 30 px
            case Constants.CODE_SPACE: return 16f / 117f; // bracket 101 x 16 px
            default: return 0f;
        }
    }

    /** distinct top coordinates of the key rows, in view coordinates */
    private int[] getRowTops(@NonNull final Keyboard keyboard) {
        final java.util.TreeSet<Integer> tops = new java.util.TreeSet<>();
        for (final Key key : keyboard.getSortedKeys()) {
            if (!key.isSpacer()) tops.add(key.getY() + getPaddingTop());
        }
        final int[] result = new int[tops.size()];
        int i = 0;
        for (final int top : tops) result[i++] = top;
        return result;
    }

    /** the key label, as capital letter for letter keys in RCB Classic style (only how it is drawn, not what is typed) */
    @Nullable
    private String getDisplayLabel(@NonNull final Key key, @Nullable final Keyboard keyboard) {
        final String label = key.getLabel();
        if (!mUppercaseLetterLabels || label == null || keyboard == null
                || key.getBackgroundType() != Key.BACKGROUND_TYPE_NORMAL
                || label.codePointCount(0, label.length()) != 1 || !Character.isLowerCase(label.codePointAt(0)))
            return label;
        // cached: labels are drawn on every animation frame in the Mechanical style
        final String cached = mUppercaseLabelCache.get(label);
        if (cached != null) return cached;
        final String upper = label.toUpperCase(keyboard.mId.getLocale());
        // keep labels like "ß" whose capital form is more than one character
        final String display = upper.codePointCount(0, upper.length()) == 1 ? upper : label;
        mUppercaseLabelCache.put(label, display);
        return display;
    }

    // Draw popup hint "..." at the center or bottom right corner of the key, depending on style.
    protected void drawKeyPopupHint(@NonNull final Key key, @NonNull final Canvas canvas,
            @NonNull final Paint paint, @NonNull final KeyDrawParams params) {
        if (TextUtils.isEmpty(mKeyPopupHintLetter)) {
            return;
        }
        final int keyWidth = key.getDrawWidth();
        final int keyHeight = key.getHeight();
        final float labelCharWidth = TypefaceUtils.getReferenceCharWidth(paint);
        final float hintX;
        final float hintBaseline = paint.ascent();
        paint.setTypeface(params.mTypeface);
        paint.setTextSize(params.mHintLetterSize);
        paint.setColor(params.mHintLabelColor);
        paint.setTextAlign(Align.CENTER);
        if (mColors.getThemeStyle().equals(STYLE_ROUNDED)) {
            if (key.getBackgroundType() == Key.BACKGROUND_TYPE_SPACEBAR)
                hintX = keyWidth + hintBaseline + labelCharWidth * 0.1f;
            else
                hintX = key.hasFunctionalBackground() || key.hasActionKeyBackground() ? keyWidth / 2.0f : keyWidth - mKeyHintLetterPadding - labelCharWidth / 2.0f;
        } else {
            hintX = keyWidth - mKeyHintLetterPadding - TypefaceUtils.getReferenceCharWidth(paint) / 2.0f;
        }
        final float hintY = keyHeight - mKeyPopupHintLetterPadding;
        canvas.drawText(mKeyPopupHintLetter, hintX, hintY, paint);
    }

    protected static void drawIcon(@NonNull final Canvas canvas,@NonNull final Drawable icon,
            final int x, final int y, final int width, final int height) {
        canvas.translate(x, y);
        icon.setBounds(0, 0, width, height);
        icon.draw(canvas);
        canvas.translate(-x, -y);
    }

    public Paint newLabelPaint(@Nullable final Key key) {
        final Paint paint = new Paint();
        paint.setAntiAlias(true);
        if (key == null) {
            paint.setTypeface(mKeyDrawParams.mTypeface);
            paint.setTextSize(mKeyDrawParams.mLabelSize);
        } else {
            paint.setColor(key.selectTextColor(mKeyDrawParams));
            paint.setTypeface(key.selectTypeface(mKeyDrawParams));
            paint.setTextSize(key.selectTextSize(mKeyDrawParams) * mFontSizeMultiplier);
        }
        return paint;
    }

    /**
     * Requests a redraw of the entire keyboard. Calling {@link #invalidate} is not sufficient
     * because the keyboard renders the keys to an off-screen buffer and an invalidate() only
     * draws the cached buffer.
     * @see #invalidateKey(Key)
     */
    public void invalidateAllKeys() {
        mInvalidatedKeys.clear();
        mInvalidateAllKeys = true;
        invalidate();
    }

    /**
     * Invalidates a key so that it will be redrawn on the next repaint. Use this method if only
     * one key is changing it's content. Any changes that affect the position or size of the key
     * may not be honored.
     * @param key key in the attached {@link Keyboard}.
     * @see #invalidateAllKeys
     */
    public void invalidateKey(@Nullable final Key key) {
        if (mInvalidateAllKeys || key == null) {
            return;
        }
        mInvalidatedKeys.add(key);
        final int x = key.getX() + getPaddingLeft();
        final int y = key.getY() + getPaddingTop();
        invalidate(x, y, x + key.getWidth(), y + key.getHeight());
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopLightingFrames();
        freeOffscreenBuffer();
    }

    @Override
    protected void onWindowVisibilityChanged(final int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != VISIBLE) stopLightingFrames();
        else reloadMechanicalLighting(); // picks up battery saver or "remove animations" changed while hidden
    }

    /** RCBBoard Mechanical: applies changed lighting settings right away, without recreating the keyboard */
    public void reloadMechanicalLighting() {
        if (mMechanicalLighting == null) return;
        stopLightingFrames();
        mMechanicalLighting = MechanicalLighting.create(getContext());
        invalidateAllKeys();
    }

    private void stopLightingFrames() {
        removeCallbacks(mLightingFrame);
        mLightingFrameScheduled = false;
    }

    /** RCBBoard Mechanical: something else lit by the keyboard's light, updated whenever the keyboard is drawn */
    public interface MechanicalFrameListener {
        void onMechanicalFrame(@NonNull MechanicalLighting lighting, long now, @NonNull KeyboardView keyboardView);
    }

    @Nullable private MechanicalFrameListener mMechanicalFrameListener;

    public void setMechanicalFrameListener(@Nullable final MechanicalFrameListener listener) {
        mMechanicalFrameListener = listener;
        invalidateAllKeys();
    }

    /** RCBBoard Mechanical: starts the reactive and ripple light at the pressed key */
    protected void onMechanicalKeyPressed(@NonNull final Key key) {
        if (mMechanicalLighting == null) return;
        mMechanicalLighting.onKeyPressed(key.getX() + key.getWidth() / 2f, key.getY() + key.getHeight() / 2f, SystemClock.uptimeMillis());
        invalidateAllKeys();
    }

    public void deallocateMemory() {
        freeOffscreenBuffer();
    }

    private void setKeyIconColor(Key key, Drawable icon, Keyboard keyboard) {
        if (key.hasActionKeyBackground()) {
            mColors.setColor(icon, ColorType.ACTION_KEY_ICON);
        } else if (key.isShift() && keyboard != null) {
            if (keyboard.mId.getElement().isAlphabetShifted())
                mColors.setColor(icon, ColorType.SHIFT_KEY_ICON);
            else
                mColors.setColor(icon, ColorType.KEY_ICON); // normal key if not shifted
        } else if (key.getBackgroundType() != Key.BACKGROUND_TYPE_NORMAL) {
            mColors.setColor(icon, ColorType.KEY_ICON);
        } else if (this instanceof PopupKeysKeyboardView) {
            mColors.setColor(icon, ColorType.POPUP_KEY_ICON);
        } else if (key.getCode() == Constants.CODE_SPACE || key.getCode() == KeyCode.ZWNJ) {
            // set color of default number pad space bar icon for Holo style, or for zero-width non-joiner (zwnj) on some layouts like nepal
            mColors.setColor(icon, ColorType.KEY_ICON);
        } else {
            mColors.setColor(icon, ColorType.KEY_TEXT);
        }
    }

}
