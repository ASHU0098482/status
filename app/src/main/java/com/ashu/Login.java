package com.ashu;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;

import org.json.JSONObject;

import com.ashu.updater.ApkVerifier;
import com.ashu.updater.UpdateManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Login {
    private Context context;
    private Utils utils;
    private ProgressBar loadingBar;
    private TextView loadingText;

    private LinearLayout rootContainer, card;
    private LinearLayout scrollContent;
    private LinearLayout inputContainer;
    private boolean isMenuStarted = false;
    private int subscriptionDaysLeft = -1;
    private EditText inputLicense;
    private Button pasteButton;
    private Button loginButton;
    private TextView title, subtitle;
    public native void sendOwnerIDToNative(String ownerId);

    public static Context globalContext;

    private static final String APP_NAME = "vip panel";
    private static final String OWNER_ID = "8Z9qRQ2zph";
    private static final String SECRET = "fddc19ec5be9ebee148b808beaa5dad04f803aac21cf6f4a224a5f832ef97dbd";
    private static final String VERSION = "2.0";
    private static final String API_URL = "https://keyauth.win/api/1.3/";

    static {
        System.loadLibrary("hawdawdawdawda");
    }

    public Login(Context context) {
        Login.globalContext = context;
        this.context = context;
        this.utils = new Utils(context);
        Init();
    }

    private void triggerHaptic(int ms) {
        try {
            Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) {
                v.vibrate(ms);
            }
        } catch (Exception ignored) {}
    }

    private void Init() {
        if (!RemoteConfig.isOnline) {
            Toast.makeText(context, "⚠️ Application is permanently offline.", Toast.LENGTH_LONG).show();
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).finishAffinity();
            }
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(0);
            return;
        }

        showNoticeIfAvailable();

        // =========================================================================
        // STEP 1: Build the Main Obsidian Glass Login Card
        // =========================================================================
        card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(
                utils.FixDP(20),
                utils.FixDP(20),
                utils.FixDP(20),
                utils.FixDP(20)
        );

        // Obsidian Glass Background with smooth 22dp squircle corners
        final GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {
                        Color.parseColor("#EE10111A"),
                        Color.parseColor("#F40A0B12")
                }
        );
        cardBg.setCornerRadius(utils.FixDP(22));
        cardBg.setStroke(utils.FixDP(1.5f), Color.parseColor("#FFB800"));
        card.setBackground(cardBg);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            card.setElevation(utils.FixDP(16));
        }

        // Breathing Animated Dual-Tone Neon Stroke on Card
        ValueAnimator cardBorderGlow = ValueAnimator.ofObject(
                new ArgbEvaluator(),
                Color.parseColor("#FFB800"), // Golden Amber
                Color.parseColor("#FFE066"), // Cyber Yellow Gold
                Color.parseColor("#F59E0B"), // Deep Warm Amber
                Color.parseColor("#FF8C00"), // Neon Dark Orange
                Color.parseColor("#FFB800")
        );
        cardBorderGlow.setDuration(4000);
        cardBorderGlow.setRepeatCount(ValueAnimator.INFINITE);
        cardBorderGlow.setRepeatMode(ValueAnimator.RESTART);
        cardBorderGlow.addUpdateListener(anim -> {
            int color = (int) anim.getAnimatedValue();
            cardBg.setStroke(utils.FixDP(1.5f), color);
        });
        cardBorderGlow.start();

        // --- 1.1 Top VIP Pill Badge ---
        TextView vipBadge = new TextView(context);
        vipBadge.setText("✦ WELCOME TO ASHU BHAI OG ✦");
        vipBadge.setTextColor(Color.parseColor("#FFB800"));
        vipBadge.setTextSize(9.5f);
        vipBadge.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            vipBadge.setLetterSpacing(0.14f);
        }
        vipBadge.setGravity(Gravity.CENTER);

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Color.parseColor("#22FFB800"));
        badgeBg.setCornerRadius(utils.FixDP(20));
        badgeBg.setStroke(utils.FixDP(1), Color.parseColor("#66FFB800"));
        vipBadge.setBackground(badgeBg);
        vipBadge.setPadding(utils.FixDP(12), utils.FixDP(4), utils.FixDP(12), utils.FixDP(4));

        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        badgeParams.setMargins(0, 0, 0, utils.FixDP(12));
        badgeParams.gravity = Gravity.CENTER_HORIZONTAL;
        vipBadge.setLayoutParams(badgeParams);
        card.addView(vipBadge);

        // --- 1.2 Logo in Glowing Halo Frame ---
        final FrameLayout logoRing = new FrameLayout(context);
        int ringSize = utils.FixDP(90);
        LinearLayout.LayoutParams ringParams = new LinearLayout.LayoutParams(ringSize, ringSize);
        ringParams.setMargins(0, 0, 0, utils.FixDP(10));
        ringParams.gravity = Gravity.CENTER_HORIZONTAL;
        logoRing.setLayoutParams(ringParams);

        GradientDrawable ringBg = new GradientDrawable();
        ringBg.setShape(GradientDrawable.OVAL);
        ringBg.setColor(Color.parseColor("#171825"));
        ringBg.setStroke(utils.FixDP(2.0f), Color.parseColor("#FFB800"));
        logoRing.setBackground(ringBg);
        logoRing.setPadding(utils.FixDP(6), utils.FixDP(6), utils.FixDP(6), utils.FixDP(6));

        final ImageView logoView = new ImageView(context);
        FrameLayout.LayoutParams logoParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        logoParams.gravity = Gravity.CENTER;
        logoView.setLayoutParams(logoParams);
        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logoView.setImageResource(R.mipmap.ic_launcher);
        logoRing.addView(logoView);
        card.addView(logoRing);

        // Soft breathing scale animation on the logo ring
        ValueAnimator logoGlowAnim = ValueAnimator.ofFloat(0.96f, 1.04f);
        logoGlowAnim.setDuration(1600);
        logoGlowAnim.setRepeatMode(ValueAnimator.REVERSE);
        logoGlowAnim.setRepeatCount(ValueAnimator.INFINITE);
        logoGlowAnim.addUpdateListener(anim -> {
            float s = (float) anim.getAnimatedValue();
            logoRing.setScaleX(s);
            logoRing.setScaleY(s);
        });
        logoGlowAnim.start();

        // Load dynamic logo from remote config if available
        if (RemoteConfig.logoUrl != null && !RemoteConfig.logoUrl.isEmpty()) {
            String logoFetchUrl = RemoteConfig.logoUrl;
            if (logoFetchUrl.contains("?")) {
                logoFetchUrl += "&t=" + System.currentTimeMillis();
            } else {
                logoFetchUrl += "?t=" + System.currentTimeMillis();
            }
            com.bumptech.glide.Glide.with(context)
                    .asBitmap()
                    .load(logoFetchUrl)
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(new com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
                        @Override
                        public void onResourceReady(@androidx.annotation.NonNull android.graphics.Bitmap resource,
                                @androidx.annotation.Nullable com.bumptech.glide.request.transition.Transition<? super android.graphics.Bitmap> transition) {
                            android.graphics.Bitmap transparentBitmap = Utils.makeBlackTransparent(resource);
                            logoView.setImageBitmap(transparentBitmap != null ? transparentBitmap : resource);
                        }

                        @Override
                        public void onLoadCleared(@androidx.annotation.Nullable android.graphics.drawable.Drawable placeholder) {}
                    });
        }

        // --- 1.3 App Title & Subtitle ---
        LinearLayout titleLayout = new LinearLayout(context);
        titleLayout.setOrientation(LinearLayout.HORIZONTAL);
        titleLayout.setGravity(Gravity.CENTER);

        String remoteAppName = RemoteConfig.appName;
        String firstWord = "ASHU";
        String secondWord = "BHAI OG";
        if (remoteAppName != null && remoteAppName.contains(" ")) {
            int spaceIdx = remoteAppName.indexOf(" ");
            firstWord = remoteAppName.substring(0, spaceIdx);
            secondWord = remoteAppName.substring(spaceIdx + 1);
        } else if (remoteAppName != null && !remoteAppName.isEmpty()) {
            firstWord = remoteAppName;
            secondWord = "";
        }

        Typeface customGamingFont = null;
        try {
            customGamingFont = Typeface.createFromAsset(context.getAssets(), "fonts/aimkill_font.ttf");
        } catch (Exception ignored) {}

        TextView titleRed = new TextView(context);
        titleRed.setText(firstWord + "  ");
        titleRed.setTextSize(23);
        titleRed.setTextColor(Color.parseColor("#FFB800"));
        titleRed.setTypeface(customGamingFont != null ? customGamingFont : Typeface.DEFAULT_BOLD);
        titleRed.setShadowLayer(18, 0, 0, Color.parseColor("#99FFB800")); // Radiant neon glow

        TextView titleWhite = new TextView(context);
        titleWhite.setText(secondWord);
        titleWhite.setTextSize(23);
        titleWhite.setTextColor(Color.WHITE);
        titleWhite.setTypeface(customGamingFont != null ? customGamingFont : Typeface.DEFAULT_BOLD);
        titleWhite.setShadowLayer(10, 0, 0, Color.parseColor("#44FFFFFF"));

        titleLayout.addView(titleRed);
        titleLayout.addView(titleWhite);
        card.addView(titleLayout);

        subtitle = new TextView(context);
        subtitle.setText("FREE FIRE MAX • SAFE & SECURE");
        subtitle.setTextSize(10.5f);
        subtitle.setTextColor(Color.parseColor("#94A3B8"));
        subtitle.setGravity(Gravity.CENTER);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            subtitle.setLetterSpacing(0.08f);
        }
        subtitle.setPadding(0, utils.FixDP(2), 0, utils.FixDP(14));
        card.addView(subtitle);

        // --- 1.5 Futuristic License Key Input Container ---
        inputContainer = new LinearLayout(context);
        inputContainer.setOrientation(LinearLayout.HORIZONTAL);
        inputContainer.setGravity(Gravity.CENTER_VERTICAL);

        final GradientDrawable inputContainerBg = new GradientDrawable();
        inputContainerBg.setColor(Color.parseColor("#141624")); // Sleek dark futuristic obsidian
        inputContainerBg.setCornerRadius(utils.FixDP(14));
        inputContainerBg.setStroke(utils.FixDP(1.2f), Color.parseColor("#2C3046"));
        inputContainer.setBackground(inputContainerBg);

        LinearLayout.LayoutParams inputContainerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        inputContainerParams.setMargins(0, utils.FixDP(4), 0, utils.FixDP(12));
        inputContainer.setLayoutParams(inputContainerParams);
        inputContainer.setPadding(
                utils.FixDP(12),
                utils.FixDP(4),
                utils.FixDP(6),
                utils.FixDP(4)
        );

        // Left Key Icon
        TextView keyIcon = new TextView(context);
        keyIcon.setText("🔑");
        keyIcon.setTextSize(14);
        keyIcon.setPadding(0, 0, utils.FixDP(6), 0);
        inputContainer.addView(keyIcon);

        // License EditText
        inputLicense = new EditText(context);
        inputLicense.setHint("ENTER LICENSE KEY");
        inputLicense.setTextSize(13.5f);
        inputLicense.setTextColor(Color.WHITE);
        inputLicense.setHintTextColor(Color.parseColor("#64748B"));
        inputLicense.setSingleLine(true);
        inputLicense.setBackground(null);
        inputLicense.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        inputLicense.setPadding(0, utils.FixDP(10), utils.FixDP(6), utils.FixDP(10));

        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        etParams.gravity = Gravity.CENTER_VERTICAL;
        inputLicense.setLayoutParams(etParams);

        inputLicense.setText(context.getSharedPreferences("ASHUPrefs", Context.MODE_PRIVATE)
                .getString("saved_license", ""));

        // Interactive focus glow transition
        inputLicense.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                inputContainerBg.setStroke(utils.FixDP(1.5f), Color.parseColor("#FFB800"));
            } else {
                inputContainerBg.setStroke(utils.FixDP(1.2f), Color.parseColor("#2C3046"));
            }
        });

        // Modern Glowing Paste Button
        pasteButton = new Button(context);
        pasteButton.setText("📋 PASTE");
        pasteButton.setTextColor(Color.parseColor("#0B0C10"));
        pasteButton.setTextSize(11);
        pasteButton.setTypeface(Typeface.DEFAULT_BOLD);
        pasteButton.setPadding(
                utils.FixDP(12),
                utils.FixDP(6),
                utils.FixDP(12),
                utils.FixDP(6)
        );

        GradientDrawable pasteBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { Color.parseColor("#FFB800"), Color.parseColor("#F59E0B") }
        );
        pasteBg.setCornerRadius(utils.FixDP(10));
        pasteButton.setBackground(pasteBg);

        LinearLayout.LayoutParams pasteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                utils.FixDP(38)
        );
        pasteParams.gravity = Gravity.CENTER_VERTICAL;
        pasteButton.setLayoutParams(pasteParams);

        pasteButton.setOnClickListener(v -> {
            triggerHaptic(25);
            try {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip().getItemCount() > 0) {
                    CharSequence pasteData = clipboard.getPrimaryClip().getItemAt(0).getText();
                    if (pasteData != null && pasteData.length() > 0) {
                        String cleanKey = pasteData.toString().trim();
                        inputLicense.setText(cleanKey);
                        inputLicense.setSelection(cleanKey.length());
                        showToast("Key Pasted! 📋");
                    } else {
                        showToast("Clipboard is empty!");
                    }
                } else {
                    showToast("Clipboard is empty!");
                }
            } catch (Exception e) {
                showToast("Failed to paste: " + e.getMessage());
            }
        });

        inputContainer.addView(inputLicense);
        inputContainer.addView(pasteButton);
        card.addView(inputContainer);

        // --- 1.6 High-Impact Primary Login Button ---
        loginButton = new Button(context);
        loginButton.setText("UNLOCK ASHU BHAI OG ➔");
        loginButton.setTextColor(Color.parseColor("#0A0B10"));
        loginButton.setTextSize(14.5f);
        loginButton.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            loginButton.setLetterSpacing(0.08f);
            loginButton.setElevation(utils.FixDP(6));
        }
        loginButton.setPadding(
                utils.FixDP(14),
                utils.FixDP(12),
                utils.FixDP(14),
                utils.FixDP(12)
        );

        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {
                        Color.parseColor("#FFB800"),
                        Color.parseColor("#FF8C00"),
                        Color.parseColor("#FFA000")
                }
        );
        btnBg.setCornerRadius(utils.FixDP(14));
        loginButton.setBackground(btnBg);
        loginButton.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, utils.FixDP(48));
        btnParams.gravity = Gravity.CENTER_HORIZONTAL;
        btnParams.setMargins(0, utils.FixDP(2), 0, utils.FixDP(12));
        loginButton.setLayoutParams(btnParams);

        // Interactive touch scale feedback with haptic vibration
        loginButton.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).setInterpolator(new DecelerateInterpolator()).start();
                triggerHaptic(20);
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(140).setInterpolator(new DecelerateInterpolator()).start();
            }
            return false;
        });

        card.addView(loginButton);

        // --- 1.7 Static Sleek OBB 56 Showcase Card ---
        final LinearLayout obbBadge = new LinearLayout(context);
        obbBadge.setOrientation(LinearLayout.VERTICAL);
        obbBadge.setGravity(Gravity.CENTER_VERTICAL);

        GradientDrawable obbBadgeBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {
                        Color.parseColor("#16120B"),
                        Color.parseColor("#211A0E"),
                        Color.parseColor("#16120B")
                }
        );
        obbBadgeBg.setCornerRadius(utils.FixDP(14));
        obbBadgeBg.setStroke(utils.FixDP(1.0f), Color.parseColor("#66FFB800"));
        obbBadge.setBackground(obbBadgeBg);
        obbBadge.setPadding(utils.FixDP(14), utils.FixDP(10), utils.FixDP(14), utils.FixDP(10));

        LinearLayout.LayoutParams obbParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        obbParams.setMargins(0, utils.FixDP(2), 0, utils.FixDP(4));
        obbBadge.setLayoutParams(obbParams);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            obbBadge.setElevation(utils.FixDP(4));
        }

        // Top Row: [OB56] + "OBB 56 PANEL" + [● ACTIVE]
        LinearLayout obbHeaderRow = new LinearLayout(context);
        obbHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        obbHeaderRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView newTag = new TextView(context);
        newTag.setText("OB56");
        newTag.setTextColor(Color.parseColor("#FFD700"));
        newTag.setTextSize(9.5f);
        newTag.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable newTagBg = new GradientDrawable();
        newTagBg.setColor(Color.parseColor("#26FFB800"));
        newTagBg.setCornerRadius(utils.FixDP(6));
        newTagBg.setStroke(utils.FixDP(1.0f), Color.parseColor("#88FFB800"));
        newTag.setBackground(newTagBg);
        newTag.setPadding(utils.FixDP(7), utils.FixDP(2.5f), utils.FixDP(7), utils.FixDP(2.5f));
        LinearLayout.LayoutParams newTagParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        newTagParams.setMargins(0, 0, utils.FixDP(8), 0);
        newTag.setLayoutParams(newTagParams);
        obbHeaderRow.addView(newTag);

        TextView obbTitle = new TextView(context);
        obbTitle.setText("OBB 56 PANEL");
        obbTitle.setTextColor(Color.parseColor("#F8FAFC"));
        obbTitle.setTextSize(13.5f);
        obbTitle.setTypeface(customGamingFont != null ? customGamingFont : Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            obbTitle.setLetterSpacing(0.08f);
        }
        obbHeaderRow.addView(obbTitle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView activeChip = new TextView(context);
        activeChip.setText("● ACTIVE");
        activeChip.setTextColor(Color.parseColor("#00E676"));
        activeChip.setTextSize(9f);
        activeChip.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable activeChipBg = new GradientDrawable();
        activeChipBg.setColor(Color.parseColor("#1A00E676"));
        activeChipBg.setCornerRadius(utils.FixDP(20));
        activeChipBg.setStroke(utils.FixDP(0.8f), Color.parseColor("#5500E676"));
        activeChip.setBackground(activeChipBg);
        activeChip.setPadding(utils.FixDP(8), utils.FixDP(2.5f), utils.FixDP(8), utils.FixDP(2.5f));
        obbHeaderRow.addView(activeChip);

        obbBadge.addView(obbHeaderRow);

        TextView obbSub = new TextView(context);
        obbSub.setText("SAFE & VERIFIED BUILD  •  READY TO INJECT");
        obbSub.setTextColor(Color.parseColor("#94A3B8"));
        obbSub.setTextSize(9.5f);
        obbSub.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            obbSub.setLetterSpacing(0.06f);
        }
        LinearLayout.LayoutParams obbSubParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        obbSubParams.setMargins(0, utils.FixDP(6), 0, 0);
        obbSub.setLayoutParams(obbSubParams);
        obbBadge.addView(obbSub);

        card.addView(obbBadge);

        // --- 1.8 Loading / Verifying Indicator Container ---
        LinearLayout loadingLayout = new LinearLayout(context);
        loadingLayout.setOrientation(LinearLayout.HORIZONTAL);
        loadingLayout.setGravity(Gravity.CENTER);
        loadingLayout.setPadding(0, utils.FixDP(6), 0, utils.FixDP(6));

        loadingBar = new ProgressBar(context);
        loadingBar.setVisibility(View.GONE);
        loadingBar.getIndeterminateDrawable().setColorFilter(Color.parseColor("#FFB800"), PorterDuff.Mode.SRC_IN);

        loadingText = new TextView(context);
        loadingText.setText("Verifying License Key...");
        loadingText.setTextColor(Color.parseColor("#FFB800"));
        loadingText.setTextSize(13);
        loadingText.setTypeface(Typeface.DEFAULT_BOLD);
        loadingText.setPadding(utils.FixDP(12), 0, 0, 0);
        loadingText.setVisibility(View.GONE);

        loadingLayout.addView(loadingBar);
        loadingLayout.addView(loadingText);
        card.addView(loadingLayout);

        // =========================================================================
        // STEP 2: Root View, Ambient Cyber Glow, and ScrollView Setup
        // =========================================================================
        rootContainer = new LinearLayout(context);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        rootContainer.setGravity(Gravity.CENTER);

        // Deep rich cyber gradient background
        GradientDrawable cyberRootBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {
                        Color.parseColor("#08090E"),
                        Color.parseColor("#10121C"),
                        Color.parseColor("#0A0B10")
                }
        );
        rootContainer.setBackground(cyberRootBg);

        ScrollView scrollView = new ScrollView(context);
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);

        scrollContent = new LinearLayout(context);
        scrollContent.setLayoutParams(new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scrollContent.setOrientation(LinearLayout.VERTICAL);
        scrollContent.setGravity(Gravity.CENTER);
        scrollContent.setPadding(
                utils.FixDP(16),
                utils.FixDP(16),
                utils.FixDP(16),
                utils.FixDP(16)
        );

        LinearLayout.LayoutParams cardLayoutParam = new LinearLayout.LayoutParams(
                utils.FixDP(315),
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardLayoutParam.gravity = Gravity.CENTER;
        cardLayoutParam.setMargins(0, 0, 0, 0);
        card.setLayoutParams(cardLayoutParam);

        scrollContent.addView(card);
        scrollView.addView(scrollContent);

        // Card + staggered children smooth entrance animations
        card.setAlpha(0f);
        card.setScaleX(0.96f);
        card.setScaleY(0.96f);
        card.setTranslationY(utils.FixDP(24));
        card.animate()
                .alpha(1f)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .translationY(0)
                .setDuration(520)
                .setInterpolator(new DecelerateInterpolator(1.8f))
                .start();

        View[] staggeredChildren = new View[] {
                vipBadge, logoRing, titleLayout, subtitle, inputContainer, loginButton, obbBadge
        };
        for (int idx = 0; idx < staggeredChildren.length; idx++) {
            View child = staggeredChildren[idx];
            if (child == null) continue;
            child.setAlpha(0f);
            child.setTranslationY(utils.FixDP(12));
            child.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(380)
                    .setStartDelay(80L + (idx * 55L))
                    .setInterpolator(new DecelerateInterpolator(1.5f))
                    .start();
        }

        boolean hasBackground = RemoteConfig.backgroundUrl != null && !RemoteConfig.backgroundUrl.isEmpty();

        if (hasBackground) {
            FrameLayout rootFrame = new FrameLayout(context);
            rootFrame.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            ImageView backgroundView = new ImageView(context);
            backgroundView.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            backgroundView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            rootFrame.addView(backgroundView);

            // Dark cinematic glass overlay over custom background
            View overlayDim = new View(context);
            overlayDim.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlayDim.setBackgroundColor(Color.parseColor("#CC08090E"));
            rootFrame.addView(overlayDim);

            rootFrame.addView(scrollView);
            rootContainer.addView(rootFrame);

            com.bumptech.glide.Glide.with(context).load(RemoteConfig.backgroundUrl).into(backgroundView);
        } else {
            FrameLayout rootFrame = new FrameLayout(context);
            rootFrame.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            rootFrame.addView(new CyberAuraBackdrop(context), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            rootFrame.addView(scrollView);
            rootContainer.addView(rootFrame);
        }

        ((Activity) context).setContentView(rootContainer);

        // Button listener
        loginButton.setOnClickListener(v -> handleLogin());
    }

    private Button createSecondaryActionButton(String title, View.OnClickListener listener) {
        Button btn = new Button(context);
        btn.setText(title);
        btn.setTextColor(Color.parseColor("#FFB800"));
        btn.setTextSize(11f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            btn.setLetterSpacing(0.06f);
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#151724"));
        bg.setCornerRadius(utils.FixDP(12));
        bg.setStroke(utils.FixDP(1), Color.parseColor("#2C3148"));
        btn.setBackground(bg);
        btn.setPadding(utils.FixDP(10), utils.FixDP(8), utils.FixDP(10), utils.FixDP(8));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, utils.FixDP(38), 1.0f);
        btn.setLayoutParams(params);

        btn.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
            }
            return false;
        });

        btn.setOnClickListener(listener);
        return btn;
    }

    private LinearLayout createDisclaimerCard() {
        LinearLayout disclaimerCard = new LinearLayout(context);
        disclaimerCard.setOrientation(LinearLayout.VERTICAL);
        disclaimerCard.setGravity(Gravity.NO_GRAVITY);

        int padH = utils.FixDP(14);
        int padV = utils.FixDP(12);
        disclaimerCard.setPadding(padH, padV, padH, padV);

        // Modern Cyber Obsidian Card Background with dynamic neon border
        final GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {
                        Color.parseColor("#EE0F1018"),
                        Color.parseColor("#F4090A11")
                }
        );
        cardBg.setCornerRadius(utils.FixDP(16));
        cardBg.setStroke(utils.FixDP(1.2f), Color.parseColor("#FFB800"));
        disclaimerCard.setBackground(cardBg);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            disclaimerCard.setElevation(utils.FixDP(10));
        }

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                utils.FixDP(315),
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.gravity = Gravity.CENTER_HORIZONTAL;
        cardParams.setMargins(0, 0, 0, utils.FixDP(16));
        disclaimerCard.setLayoutParams(cardParams);

        // --- 1. Header: 🛡️ DISCLAIMERS ---
        TextView disclaimerTitle = new TextView(context);
        disclaimerTitle.setText("🛡️ SECURITY & USAGE GUIDELINES");
        disclaimerTitle.setTextColor(Color.parseColor("#FFB800"));
        disclaimerTitle.setTextSize(11.5f);
        disclaimerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            disclaimerTitle.setLetterSpacing(0.04f);
        }
        disclaimerTitle.setPadding(0, 0, 0, utils.FixDP(4));
        disclaimerCard.addView(disclaimerTitle);

        // --- 2. Disclaimer Text Items ---
        String[] disclaimers = new String[] {
                "• Not responsible for account bans. Use at own risk!",
                "• Not permitted in official tournaments & competitions!",
                "• Designed solely for enhanced in-game experience."
        };

        for (String item : disclaimers) {
            TextView tv = new TextView(context);
            tv.setText(item);
            tv.setTextColor(Color.parseColor("#CBD5E1"));
            tv.setTextSize(9.5f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setLineSpacing(0, 1.15f);
            tv.setPadding(0, utils.FixDP(1), 0, utils.FixDP(1));
            disclaimerCard.addView(tv);
        }

        // --- 3. STRICT NO-REFUND POLICY Box ---
        final LinearLayout refundBox = new LinearLayout(context);
        refundBox.setOrientation(LinearLayout.VERTICAL);
        refundBox.setPadding(
                utils.FixDP(10),
                utils.FixDP(8),
                utils.FixDP(10),
                utils.FixDP(8)
        );

        final GradientDrawable refundBg = new GradientDrawable();
        refundBg.setColor(Color.parseColor("#221215")); // Dark luxury red tint
        refundBg.setCornerRadius(utils.FixDP(10));
        refundBg.setStroke(utils.FixDP(1), Color.parseColor("#EF4444"));
        refundBox.setBackground(refundBg);

        LinearLayout.LayoutParams refundParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        refundParams.setMargins(0, utils.FixDP(8), 0, utils.FixDP(8));
        refundBox.setLayoutParams(refundParams);

        TextView refundTitle = new TextView(context);
        refundTitle.setText("⚠️ STRICT NO-REFUND POLICY :");
        refundTitle.setTextColor(Color.parseColor("#FF4D4D"));
        refundTitle.setTextSize(10.5f);
        refundTitle.setTypeface(Typeface.DEFAULT_BOLD);
        refundTitle.setPadding(0, 0, 0, utils.FixDP(2));
        refundBox.addView(refundTitle);

        TextView refundMsg1 = new TextView(context);
        refundMsg1.setText("• If the panel does not work on your specific device, NO refund will be issued.");
        refundMsg1.setTextColor(Color.parseColor("#FECACA"));
        refundMsg1.setTextSize(9f);
        refundMsg1.setTypeface(Typeface.DEFAULT_BOLD);
        refundMsg1.setPadding(0, 0, 0, utils.FixDP(1));
        refundBox.addView(refundMsg1);

        TextView refundMsg2 = new TextView(context);
        refundMsg2.setText("• Refunds are ONLY provided if the panel server is globally down for all users.");
        refundMsg2.setTextColor(Color.parseColor("#FECACA"));
        refundMsg2.setTextSize(9f);
        refundMsg2.setTypeface(Typeface.DEFAULT_BOLD);
        refundMsg2.setPadding(0, 0, 0, utils.FixDP(1));
        refundBox.addView(refundMsg2);

        TextView refundMsg3 = new TextView(context);
        refundMsg3.setText("• Device incompatibility is non-refundable. Please verify before use.");
        refundMsg3.setTextColor(Color.parseColor("#F87171"));
        refundMsg3.setTextSize(8.5f);
        refundBox.addView(refundMsg3);

        disclaimerCard.addView(refundBox);

        // --- 4. Divider Line ---
        View divider = new View(context);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, utils.FixDP(1)));
        divider.setBackgroundColor(Color.parseColor("#26293A"));
        LinearLayout.LayoutParams divParams = (LinearLayout.LayoutParams) divider.getLayoutParams();
        divParams.setMargins(0, utils.FixDP(2), 0, utils.FixDP(6));
        disclaimerCard.addView(divider);

        // --- 5. System & Compatibility Specs (2x2 Grid) ---
        String apkVersion = "V86.0";
        try {
            android.content.pm.PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            apkVersion = "V" + pInfo.versionName;
        } catch (Exception ignored) {}

        // Row 1: APK & GAME
        LinearLayout specRow1 = new LinearLayout(context);
        specRow1.setOrientation(LinearLayout.HORIZONTAL);
        specRow1.setGravity(Gravity.CENTER_VERTICAL);
        specRow1.setPadding(0, utils.FixDP(2), 0, utils.FixDP(2));

        TextView tvApk = createCompactBadge("📱 APK: " + apkVersion, "#FFB800");
        TextView tvGame = createCompactBadge("🎮 FF MAX 64BIT", "#FFFFFF");
        specRow1.addView(tvApk);
        specRow1.addView(tvGame);
        disclaimerCard.addView(specRow1);

        // Row 2: ARCH & SERVER STATUS with Pulsing Green Dot
        LinearLayout specRow2 = new LinearLayout(context);
        specRow2.setOrientation(LinearLayout.HORIZONTAL);
        specRow2.setGravity(Gravity.CENTER_VERTICAL);
        specRow2.setPadding(0, utils.FixDP(2), 0, utils.FixDP(2));

        TextView tvArch = createCompactBadge("⚙️ ARM64-V8A (x64)", "#94A3B8");
        specRow2.addView(tvArch);

        LinearLayout statusContainer = new LinearLayout(context);
        statusContainer.setOrientation(LinearLayout.HORIZONTAL);
        statusContainer.setGravity(Gravity.CENTER_VERTICAL);
        statusContainer.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        final View liveDot = new View(context);
        int dotSize = utils.FixDP(7);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dotSize, dotSize);
        dotParams.setMargins(0, 0, utils.FixDP(5), 0);
        liveDot.setLayoutParams(dotParams);
        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);
        dotDrawable.setColor(Color.parseColor("#00E676"));
        liveDot.setBackground(dotDrawable);
        statusContainer.addView(liveDot);

        TextView tvStatus = new TextView(context);
        tvStatus.setText("SERVER: ONLINE");
        tvStatus.setTextColor(Color.parseColor("#00E676"));
        tvStatus.setTextSize(9f);
        tvStatus.setTypeface(Typeface.DEFAULT_BOLD);
        statusContainer.addView(tvStatus);

        specRow2.addView(statusContainer);
        disclaimerCard.addView(specRow2);

        // Live pulse animation on server dot
        ValueAnimator pulseAnim = ValueAnimator.ofFloat(0.3f, 1.0f);
        pulseAnim.setDuration(750);
        pulseAnim.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnim.addUpdateListener(anim -> {
            float val = (float) anim.getAnimatedValue();
            liveDot.setAlpha(val);
            liveDot.setScaleX(val * 0.4f + 0.8f);
            liveDot.setScaleY(val * 0.4f + 0.8f);
        });
        pulseAnim.start();

        // Dynamic Breathing Golden Glow Border for Disclaimer Card
        ValueAnimator borderGlowAnim = ValueAnimator.ofObject(
                new ArgbEvaluator(),
                Color.parseColor("#FFD700"),
                Color.parseColor("#F59E0B"),
                Color.parseColor("#D97706"),
                Color.parseColor("#FFD700")
        );
        borderGlowAnim.setDuration(3500);
        borderGlowAnim.setRepeatCount(ValueAnimator.INFINITE);
        borderGlowAnim.setRepeatMode(ValueAnimator.RESTART);
        borderGlowAnim.addUpdateListener(anim -> {
            int animatedColor = (int) anim.getAnimatedValue();
            cardBg.setStroke(utils.FixDP(1.2f), animatedColor);
        });
        borderGlowAnim.start();

        // Entrance Animation with gentle bounce
        disclaimerCard.setAlpha(0f);
        disclaimerCard.setScaleX(0.95f);
        disclaimerCard.setScaleY(0.95f);
        disclaimerCard.setTranslationY(utils.FixDP(30));
        disclaimerCard.animate()
                .alpha(1f)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .translationY(0)
                .setDuration(600)
                .setStartDelay(150)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();

        return disclaimerCard;
    }

    private TextView createCompactBadge(String text, String colorHex) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextColor(Color.parseColor(colorHex));
        tv.setTextSize(9f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return tv;
    }

    private void handleLogin() {
        final String licenseKey = inputLicense.getText().toString().trim();
        if (licenseKey.isEmpty()) {
            triggerHaptic(40);
            showToast("License key required.");
            return;
        }

        if (!RemoteConfig.isOnline) {
            new Handler(Looper.getMainLooper()).post(() -> {
                showNoticeIfAvailable();
                showToast("❌ Access Disabled. Please check update notice.");
            });
            return;
        }

        loginButton.setEnabled(false);
        loadingBar.setVisibility(View.VISIBLE);
        loadingText.setVisibility(View.VISIBLE);
        setStatus("🔄 Connecting to VIP Gateway...", Color.parseColor("#FFB800"), true);

        new Thread(() -> {
            try {
                String hwid = getHWID();

                String encodedName = java.net.URLEncoder.encode(
                        RemoteConfig.keyauthAppName != null ? RemoteConfig.keyauthAppName : "vip panel", "UTF-8");
                String encodedSecret = java.net.URLEncoder.encode(
                        RemoteConfig.keyauthSecret != null ? RemoteConfig.keyauthSecret : SECRET, "UTF-8");
                String initUrl = RemoteConfig.keyauthUrl + "?type=init&ver=" + RemoteConfig.keyauthVersion
                        + "&name=" + encodedName + "&ownerid=" + RemoteConfig.keyauthOwnerId
                        + "&secret=" + encodedSecret;
                JSONObject initRes = sendRequest(initUrl);

                if (!initRes.getBoolean("success")) {
                    postError("❌ Init failed: " + initRes.optString("message"));
                    return;
                }

                setStatus("🔐 Decrypting & verifying license...", Color.parseColor("#FFB800"), true);

                String encodedKey = java.net.URLEncoder.encode(licenseKey, "UTF-8");
                String encodedHwid = java.net.URLEncoder.encode(hwid, "UTF-8");
                String loginUrl = RemoteConfig.keyauthUrl + "?type=license&key=" + encodedKey
                        + "&hwid=" + encodedHwid
                        + "&sessionid=" + initRes.getString("sessionid")
                        + "&name=" + encodedName
                        + "&ownerid=" + RemoteConfig.keyauthOwnerId
                        + "&ver=" + RemoteConfig.keyauthVersion;
                JSONObject loginRes = sendRequest(loginUrl);

                if (loginRes.getBoolean("success")) {
                    subscriptionDaysLeft = extractDaysLeft(loginRes);
                    sendOwnerIDToNative(RemoteConfig.keyauthOwnerId);
                    context.getSharedPreferences("ASHUPrefs", Context.MODE_PRIVATE)
                            .edit().putString("saved_license", licenseKey).apply();
                    Menu.userLicenseKey = licenseKey;

                    new Handler(Looper.getMainLooper()).post(() -> {
                        triggerHaptic(50);
                        showGameSelectorScreen();
                    });

                } else {
                    postError("❌ Login failed: " + loginRes.optString("message"));
                }

            } catch (Exception e) {
                postError("❌ Error: " + e.getMessage());
            }
        }).start();
    }

    private int extractDaysLeft(JSONObject loginRes) {
        if (loginRes == null) {
            return -1;
        }
        try {
            JSONObject info = loginRes.optJSONObject("info");
            if (info == null) {
                return -1;
            }
            org.json.JSONArray subs = info.optJSONArray("subscriptions");
            if (subs == null || subs.length() == 0) {
                return -1;
            }
            JSONObject sub = subs.optJSONObject(0);
            if (sub == null) {
                return -1;
            }
            long timeLeftSec = sub.optLong("timeleft", 0L);
            if (timeLeftSec <= 0L) {
                String expiryStr = sub.optString("expiry", "").trim();
                if (!expiryStr.isEmpty()) {
                    try {
                        long expiryEpoch = Long.parseLong(expiryStr);
                        long nowSec = System.currentTimeMillis() / 1000L;
                        timeLeftSec = expiryEpoch - nowSec;
                    } catch (NumberFormatException ignored) {}
                }
            }
            if (timeLeftSec > 0L) {
                long days = timeLeftSec / 86400L;
                if (days <= 0L) {
                    days = 1L;
                }
                return days > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) days;
            }
        } catch (Exception ignored) {}
        return -1;
    }

    private LinearLayout buildSubscriptionBadgeCard(int daysLeft, Typeface customFont) {
        LinearLayout subCard = new LinearLayout(context);
        subCard.setOrientation(LinearLayout.VERTICAL);
        subCard.setPadding(utils.FixDP(14), utils.FixDP(12), utils.FixDP(14), utils.FixDP(12));

        GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { Color.parseColor("#EE141522"), Color.parseColor("#F41C160C") }
        );
        cardBg.setCornerRadius(utils.FixDP(16));
        cardBg.setStroke(utils.FixDP(1.2f), Color.parseColor("#77FFB800"));
        subCard.setBackground(cardBg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            subCard.setElevation(utils.FixDP(6));
        }

        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelTv = new TextView(context);
        labelTv.setText("SUBSCRIPTION VALIDITY");
        labelTv.setTextColor(Color.parseColor("#94A3B8"));
        labelTv.setTextSize(9.5f);
        labelTv.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            labelTv.setLetterSpacing(0.10f);
        }
        topRow.addView(labelTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final boolean isLifetime = daysLeft > 36500;
        TextView tierBadge = new TextView(context);
        tierBadge.setText(isLifetime ? "✦ LIFETIME" : "VIP LICENSE");
        tierBadge.setTextColor(Color.parseColor(isLifetime ? "#FFD700" : "#00E676"));
        tierBadge.setTextSize(9.5f);
        tierBadge.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable tierBg = new GradientDrawable();
        tierBg.setColor(Color.parseColor(isLifetime ? "#26FFB800" : "#1A00E676"));
        tierBg.setCornerRadius(utils.FixDP(20));
        tierBg.setStroke(utils.FixDP(1f), Color.parseColor(isLifetime ? "#88FFB800" : "#5500E676"));
        tierBadge.setBackground(tierBg);
        tierBadge.setPadding(utils.FixDP(9), utils.FixDP(3), utils.FixDP(9), utils.FixDP(3));
        topRow.addView(tierBadge);
        subCard.addView(topRow);

        String mainText;
        int mainColor;
        int progressPct;
        if (isLifetime) {
            mainText = "LIFETIME ACCESS";
            mainColor = Color.parseColor("#FFD700");
            progressPct = 100;
        } else if (daysLeft > 0) {
            mainText = daysLeft + (daysLeft == 1 ? " DAY LEFT" : " DAYS LEFT");
            mainColor = daysLeft <= 3 ? Color.parseColor("#FB7185") : Color.WHITE;
            progressPct = Math.min(100, Math.max(10, Math.round((daysLeft / 30f) * 100f)));
        } else {
            mainText = "ACTIVE LICENSE";
            mainColor = Color.parseColor("#00E676");
            progressPct = 100;
        }

        TextView daysTv = new TextView(context);
        daysTv.setText(mainText);
        daysTv.setTextColor(mainColor);
        daysTv.setTextSize(19f);
        daysTv.setTypeface(customFont != null ? customFont : Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            daysTv.setLetterSpacing(0.06f);
        }
        LinearLayout.LayoutParams daysLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        daysLp.setMargins(0, utils.FixDP(6), 0, utils.FixDP(8));
        subCard.addView(daysTv, daysLp);

        FrameLayout barTrack = new FrameLayout(context);
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(Color.parseColor("#1D2233"));
        trackBg.setCornerRadius(utils.FixDP(99));
        barTrack.setBackground(trackBg);
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, utils.FixDP(5));
        subCard.addView(barTrack, trackLp);

        View barFill = new View(context);
        GradientDrawable fillBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {
                        Color.parseColor("#FFB800"),
                        Color.parseColor(isLifetime ? "#00E676" : "#FF8C00")
                }
        );
        fillBg.setCornerRadius(utils.FixDP(99));
        barFill.setBackground(fillBg);
        int fillWidth = utils.FixDP(Math.max(24, (int) (298 * (progressPct / 100f))));
        barTrack.addView(barFill, new FrameLayout.LayoutParams(
                fillWidth, ViewGroup.LayoutParams.MATCH_PARENT));

        return subCard;
    }

    private void showGameSelectorScreen() {
        if (scrollContent == null) {
            return;
        }
        scrollContent.removeAllViews();

        Typeface customGamingFont = null;
        try {
            customGamingFont = Typeface.createFromAsset(context.getAssets(), "fonts/aimkill_font.ttf");
        } catch (Exception ignored) {}

        LinearLayout selectorContainer = new LinearLayout(context);
        selectorContainer.setOrientation(LinearLayout.VERTICAL);
        selectorContainer.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams containerLp = new LinearLayout.LayoutParams(
                utils.FixDP(328),
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        containerLp.gravity = Gravity.CENTER;
        selectorContainer.setLayoutParams(containerLp);

        // --- Header Row ---
        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerLp.setMargins(0, 0, 0, utils.FixDP(14));

        LinearLayout headerTextCol = new LinearLayout(context);
        headerTextCol.setOrientation(LinearLayout.VERTICAL);

        TextView headerTitle = new TextView(context);
        headerTitle.setText("SELECT GAME");
        headerTitle.setTextColor(Color.parseColor("#FFB800"));
        headerTitle.setTextSize(20f);
        headerTitle.setTypeface(customGamingFont != null ? customGamingFont : Typeface.DEFAULT_BOLD);
        headerTitle.setShadowLayer(14, 0, 0, Color.parseColor("#88FFB800"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            headerTitle.setLetterSpacing(0.08f);
        }
        headerTextCol.addView(headerTitle);

        TextView headerSub = new TextView(context);
        headerSub.setText("Choose Free Fire India or MAX to launch");
        headerSub.setTextColor(Color.parseColor("#94A3B8"));
        headerSub.setTextSize(11f);
        headerTextCol.addView(headerSub);

        headerRow.addView(headerTextCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView readyBadge = new TextView(context);
        readyBadge.setText("● VERIFIED");
        readyBadge.setTextColor(Color.parseColor("#00E676"));
        readyBadge.setTextSize(9.5f);
        readyBadge.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable readyBg = new GradientDrawable();
        readyBg.setColor(Color.parseColor("#1A00E676"));
        readyBg.setCornerRadius(utils.FixDP(20));
        readyBg.setStroke(utils.FixDP(1), Color.parseColor("#5500E676"));
        readyBadge.setBackground(readyBg);
        readyBadge.setPadding(utils.FixDP(10), utils.FixDP(5), utils.FixDP(10), utils.FixDP(5));
        headerRow.addView(readyBadge);

        selectorContainer.addView(headerRow, headerLp);

        // --- Subscription Days Left / Lifetime Card ---
        LinearLayout subCard = buildSubscriptionBadgeCard(subscriptionDaysLeft, customGamingFont);
        LinearLayout.LayoutParams subCardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subCardLp.setMargins(0, 0, 0, utils.FixDP(14));
        selectorContainer.addView(subCard, subCardLp);

        // Detect installed India / MAX packages
        final String[] indiaCandidates = new String[] {
                "com.garena.game.fin",
                "com.garena.game.ffi",
                "com.dts.freefireth"
        };
        final String indiaPkg = findInstalledPackage(indiaCandidates);
        final String maxPkg = findInstalledPackage(new String[] { "com.dts.freefiremax" });

        // --- Card 1: Free Fire India ---
        View indiaCard = buildGameSelectorCard(
                R.drawable.ic_ff_india,
                "FREE FIRE INDIA",
                indiaPkg != null ? indiaPkg : "com.dts.freefireth",
                indiaPkg != null,
                "LAUNCH FREE FIRE INDIA ➔",
                Color.parseColor("#FFB800"),
                Color.parseColor("#FF7A00"),
                Color.parseColor("#FFB800"),
                v -> launchSelectedGame(
                        indiaPkg != null ? indiaPkg : findInstalledPackage(indiaCandidates),
                        "Free Fire India"
                )
        );
        LinearLayout.LayoutParams indiaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        indiaLp.setMargins(0, 0, 0, utils.FixDP(14));
        selectorContainer.addView(indiaCard, indiaLp);

        // --- Card 2: Free Fire MAX ---
        View maxCard = buildGameSelectorCard(
                R.drawable.ic_ff_max,
                "FREE FIRE MAX",
                "com.dts.freefiremax",
                maxPkg != null,
                "LAUNCH FREE FIRE MAX ➔",
                Color.parseColor("#38BDF8"),
                Color.parseColor("#6366F1"),
                Color.parseColor("#38BDF8"),
                v -> launchSelectedGame(
                        maxPkg != null ? maxPkg : findInstalledPackage(new String[] { "com.dts.freefiremax" }),
                        "Free Fire MAX"
                )
        );
        LinearLayout.LayoutParams maxLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        maxLp.setMargins(0, 0, 0, utils.FixDP(14));
        selectorContainer.addView(maxCard, maxLp);

        // --- Bottom Refresh / Switch Key Row ---
        LinearLayout bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bottomLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bottomLp.setMargins(0, utils.FixDP(4), 0, 0);

        Button refreshBtn = createSecondaryActionButton("🔄 REFRESH APPS", v -> {
            triggerHaptic(20);
            showGameSelectorScreen();
        });
        LinearLayout.LayoutParams refLp = new LinearLayout.LayoutParams(0, utils.FixDP(40), 1f);
        refLp.setMargins(0, 0, utils.FixDP(6), 0);
        bottomRow.addView(refreshBtn, refLp);

        Button switchKeyBtn = createSecondaryActionButton("🔑 SWITCH KEY", v -> {
            triggerHaptic(20);
            Init();
        });
        switchKeyBtn.setTextColor(Color.parseColor("#FB7185"));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(0, utils.FixDP(40), 1f);
        swLp.setMargins(utils.FixDP(6), 0, 0, 0);
        bottomRow.addView(switchKeyBtn, swLp);

        selectorContainer.addView(bottomRow, bottomLp);

        scrollContent.addView(selectorContainer);

        selectorContainer.setAlpha(0f);
        selectorContainer.setTranslationY(utils.FixDP(24));
        selectorContainer.animate()
                .alpha(1f)
                .translationY(0)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private LinearLayout buildGameSelectorCard(
            int iconResId,
            String gameTitle,
            String packageLabel,
            boolean isInstalled,
            String buttonText,
            int btnStartColor,
            int btnEndColor,
            int strokeColor,
            View.OnClickListener onLaunchClick) {

        LinearLayout gameCard = new LinearLayout(context);
        gameCard.setOrientation(LinearLayout.VERTICAL);
        gameCard.setPadding(utils.FixDP(16), utils.FixDP(16), utils.FixDP(16), utils.FixDP(16));

        GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] { Color.parseColor("#EE121420"), Color.parseColor("#F40A0B12") }
        );
        cardBg.setCornerRadius(utils.FixDP(18));
        cardBg.setStroke(utils.FixDP(1.3f), strokeColor);
        gameCard.setBackground(cardBg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            gameCard.setElevation(utils.FixDP(10));
        }

        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        topLp.setMargins(0, 0, 0, utils.FixDP(14));

        // Framed Game Logo with rounded corners
        FrameLayout logoFrame = new FrameLayout(context);
        GradientDrawable logoFrameBg = new GradientDrawable();
        logoFrameBg.setColor(Color.parseColor("#0D101B"));
        logoFrameBg.setCornerRadius(utils.FixDP(14));
        logoFrameBg.setStroke(utils.FixDP(1.5f), strokeColor);
        logoFrame.setBackground(logoFrameBg);
        logoFrame.setPadding(utils.FixDP(4), utils.FixDP(4), utils.FixDP(4), utils.FixDP(4));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            logoFrame.setElevation(utils.FixDP(6));
        }

        ImageView logoIv = new ImageView(context);
        logoIv.setImageResource(iconResId);
        logoIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            logoIv.setClipToOutline(true);
            logoIv.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), utils.FixDP(11));
                }
            });
        }
        logoFrame.addView(logoIv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(utils.FixDP(62), utils.FixDP(62));
        logoLp.setMargins(0, 0, utils.FixDP(14), 0);
        topRow.addView(logoFrame, logoLp);

        LinearLayout metaCol = new LinearLayout(context);
        metaCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(gameTitle);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(16f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            titleTv.setLetterSpacing(0.05f);
        }
        metaCol.addView(titleTv);

        TextView pkgTv = new TextView(context);
        pkgTv.setText(packageLabel);
        pkgTv.setTextColor(Color.parseColor("#94A3B8"));
        pkgTv.setTextSize(10.5f);
        pkgTv.setTypeface(Typeface.MONOSPACE);
        pkgTv.setPadding(0, utils.FixDP(2), 0, utils.FixDP(6));
        metaCol.addView(pkgTv);

        TextView statusBadge = new TextView(context);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(utils.FixDP(8));
        if (isInstalled) {
            statusBadge.setText("● INSTALLED");
            statusBadge.setTextColor(Color.parseColor("#00E676"));
            badgeBg.setColor(Color.parseColor("#1A00E676"));
            badgeBg.setStroke(utils.FixDP(1), Color.parseColor("#5500E676"));
        } else {
            statusBadge.setText("○ NOT INSTALLED");
            statusBadge.setTextColor(Color.parseColor("#F59E0B"));
            badgeBg.setColor(Color.parseColor("#1AF59E0B"));
            badgeBg.setStroke(utils.FixDP(1), Color.parseColor("#55F59E0B"));
        }
        statusBadge.setBackground(badgeBg);
        statusBadge.setTextSize(9f);
        statusBadge.setTypeface(Typeface.DEFAULT_BOLD);
        statusBadge.setPadding(utils.FixDP(8), utils.FixDP(3), utils.FixDP(8), utils.FixDP(3));
        metaCol.addView(statusBadge, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        topRow.addView(metaCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        gameCard.addView(topRow, topLp);

        Button launchBtn = new Button(context);
        launchBtn.setText(buttonText);
        launchBtn.setTextColor(Color.parseColor("#090B12"));
        launchBtn.setTextSize(13f);
        launchBtn.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            launchBtn.setLetterSpacing(0.06f);
            launchBtn.setElevation(utils.FixDP(4));
        }

        GradientDrawable btnGrad = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { btnStartColor, btnEndColor }
        );
        btnGrad.setCornerRadius(utils.FixDP(12));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            launchBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x44FFFFFF), btnGrad, null));
        } else {
            launchBtn.setBackground(btnGrad);
        }
        launchBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, utils.FixDP(46)));

        launchBtn.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
                triggerHaptic(20);
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
            }
            return false;
        });
        launchBtn.setOnClickListener(onLaunchClick);

        gameCard.addView(launchBtn);
        return gameCard;
    }

    private String findInstalledPackage(String[] candidates) {
        if (context == null || candidates == null) {
            return null;
        }
        android.content.pm.PackageManager pm = context.getPackageManager();
        for (String pkg : candidates) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (Exception ignored) {}
            try {
                if (pm.getLaunchIntentForPackage(pkg) != null) {
                    return pkg;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void launchSelectedGame(String pkg, String displayName) {
        if (pkg == null || pkg.trim().isEmpty()) {
            triggerHaptic(45);
            showToast(displayName + " not installed on this device!");
            return;
        }

        triggerHaptic(50);
        Menu.selectedTargetPackage = pkg;
        if (!isMenuStarted) {
            isMenuStarted = true;
            new Menu(context, 1);
        }

        try {
            Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(pkg);
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launchIntent);
                return;
            }
        } catch (Exception ignored) {}

        String[] fallbackActivities = new String[] {
                pkg + ".FFMainActivity",
                "com.dts.freefiremax.FFMainActivity",
                "com.dts.freefireth.FFMainActivity",
                "com.epicgames.ue4.SplashActivity"
        };
        for (String activityName : fallbackActivities) {
            try {
                Intent fallback = new Intent(Intent.ACTION_MAIN);
                fallback.addCategory(Intent.CATEGORY_LAUNCHER);
                fallback.setClassName(pkg, activityName);
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(fallback);
                return;
            } catch (Exception ignored) {}
        }

        showToast("Unable to launch " + displayName + ".");
    }

    private static final class CyberAuraBackdrop extends View {
        private final android.graphics.Paint bgPaint = new android.graphics.Paint();
        private final android.graphics.Paint auraPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint gridPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint particlePaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private float phase = 0f;
        private ValueAnimator animator;

        CyberAuraBackdrop(Context ctx) {
            super(ctx);
            gridPaint.setColor(0x0DFFB800);
            gridPaint.setStrokeWidth(1.0f);
            gridPaint.setStyle(android.graphics.Paint.Style.STROKE);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (animator == null) {
                animator = ValueAnimator.ofFloat(0f, 1f);
                animator.setDuration(10000);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setRepeatMode(ValueAnimator.RESTART);
                animator.setInterpolator(new android.view.animation.LinearInterpolator());
                animator.addUpdateListener(anim -> {
                    phase = (float) anim.getAnimatedValue();
                    invalidate();
                });
            }
            if (!animator.isRunning()) {
                animator.start();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            if (animator != null) {
                animator.cancel();
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            bgPaint.setShader(new android.graphics.LinearGradient(
                    0f, 0f, w * 0.35f, h,
                    new int[]{0xFF06070C, 0xFF0C0E18, 0xFF07080D},
                    new float[]{0f, 0.5f, 1f},
                    android.graphics.Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, w, h, bgPaint);

            double angle = phase * Math.PI * 2.0;
            float dx = (float) Math.sin(angle) * w * 0.045f;
            float dy = (float) Math.cos(angle) * h * 0.035f;

            // Top-right Golden Ambient Aura
            float cx1 = w * 0.85f + dx;
            float cy1 = h * 0.16f + dy;
            float r1 = Math.max(w, h) * 0.52f;
            auraPaint.setShader(new android.graphics.RadialGradient(
                    cx1, cy1, r1,
                    new int[]{0x26FFB800, 0x0BFF8C00, 0x00000000},
                    new float[]{0f, 0.45f, 1f},
                    android.graphics.Shader.TileMode.CLAMP));
            canvas.drawCircle(cx1, cy1, r1, auraPaint);

            // Bottom-left Deep Indigo Aura
            float cx2 = w * 0.14f - dx;
            float cy2 = h * 0.84f - dy;
            float r2 = Math.max(w, h) * 0.55f;
            auraPaint.setShader(new android.graphics.RadialGradient(
                    cx2, cy2, r2,
                    new int[]{0x246366F1, 0x0A38BDF8, 0x00000000},
                    new float[]{0f, 0.45f, 1f},
                    android.graphics.Shader.TileMode.CLAMP));
            canvas.drawCircle(cx2, cy2, r2, auraPaint);

            float density = getResources().getDisplayMetrics().density;
            float step = 46f * density;
            for (float x = step * 0.5f; x < w; x += step) {
                canvas.drawLine(x, 0f, x, h, gridPaint);
            }
            for (float y = step * 0.5f; y < h; y += step) {
                canvas.drawLine(0f, y, w, y, gridPaint);
            }

            // Drifting golden/cyan ambient micro-particles
            for (int i = 0; i < 14; i++) {
                float px = ((i * 197 + 53) % 100) / 100f * w;
                float py = ((((i * 271 + 29) % 100) / 100f) + (1.0f - phase * (0.22f + (i % 3) * 0.07f))) % 1.0f * h;
                float pulse = 0.4f + 0.6f * (float) Math.sin(angle + i);
                particlePaint.setColor(i % 2 == 0 ? 0xFFFFB800 : 0xFF38BDF8);
                particlePaint.setAlpha((int) (35 + 70 * pulse));
                canvas.drawCircle(px, py, (1.2f + (i % 2) * 0.7f) * density, particlePaint);
            }
        }
    }

    private void setStatus(String message, int color, boolean showProgress) {
        new Handler(Looper.getMainLooper()).post(() -> {
            loadingText.setText(message);
            loadingText.setTextColor(color);
            loadingBar.setVisibility(showProgress ? View.VISIBLE : View.GONE);
        });
    }

    private void postError(String message) {
        new Handler(Looper.getMainLooper()).post(() -> {
            triggerHaptic(40);
            showToast(message);
            loginButton.setEnabled(true);
            loadingBar.setVisibility(View.GONE);
            loadingText.setVisibility(View.GONE);
        });
    }

    private JSONObject sendRequest(String urlString) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        java.io.InputStream stream = conn.getResponseCode() >= 400
                ? conn.getErrorStream() : conn.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) response.append(line);
        reader.close();
        String raw = response.toString().trim();
        if (!raw.startsWith("{")) {
            return new JSONObject("{\"success\":false,\"message\":\"Server error: " + raw + "\"}");
        }
        return new JSONObject(raw);
    }

    private void showToast(final String message) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    public static void showToastFromNative(final Context context, final String message) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    private String getHWID() {
        String rawHwid = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        if (rawHwid == null || rawHwid.isEmpty()) {
            rawHwid = "defaultandroidid12345";
        }
        String combined = rawHwid + "-vip-panel-hwid-secure";
        return combined.substring(0, Math.max(20, combined.length()));
    }

    private void showNoticeIfAvailable() {
        if (RemoteConfig.showNotice && RemoteConfig.noticeMessage != null && !RemoteConfig.noticeMessage.isEmpty()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    String noticeTitle = (RemoteConfig.noticeTitle != null && !RemoteConfig.noticeTitle.isEmpty())
                            ? RemoteConfig.noticeTitle : "📢 Notice";
                    new android.app.AlertDialog.Builder(context, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(noticeTitle)
                            .setMessage(RemoteConfig.noticeMessage)
                            .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                            .create()
                            .show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, 600);
        }
    }

    private void checkOnlineUpdate() {
        showToast("🔍 Checking for updates online...");

        if (context instanceof Activity) {
            UpdateManager.getInstance(context).ensureInstallPermission((Activity) context, 102);
        }

        new Thread(() -> {
            RemoteConfig.fetchConfig(() -> {
                long installedVersion = ApkVerifier.getInstalledVersionCode(context);
                String tempName = "";
                try {
                    tempName = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
                } catch (Exception ignored) {}
                final String installedVersionName = tempName;

                long remoteVersion = RemoteConfig.remoteVersionCode;
                String remoteVersionName = RemoteConfig.versionName;
                String releaseNotes = RemoteConfig.releaseNotes;
                String apkUrl = RemoteConfig.updateUrl;

                new Handler(Looper.getMainLooper()).post(() -> {
                    if (remoteVersion > installedVersion) {
                        showOnlineUpdateDialog(remoteVersionName, releaseNotes, apkUrl);
                    } else if (installedVersion > 0) {
                        showToast("✅ You are using the latest version! (v" + (installedVersionName != null && !installedVersionName.isEmpty() ? installedVersionName : installedVersion) + ")");
                    } else {
                        showToast("❌ Unable to verify current version.");
                    }
                });
            });
        }).start();
    }

    private void showOnlineUpdateDialog(String remoteVersionName, String releaseNotes, String apkUrl) {
        if (context instanceof Activity && ((Activity) context).isFinishing()) {
            return;
        }

        String title = "🔄 UPDATE AVAILABLE";
        String notes = (releaseNotes != null && !releaseNotes.trim().isEmpty())
                ? "\n\nWhat's new:\n" + releaseNotes
                : "";
        String msg = "A new update (v" + remoteVersionName + ") is available!" + notes + "\n\nTap 'UPDATE NOW' to install the latest version.";

        try {
            android.app.AlertDialog.Builder builder;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                builder = new android.app.AlertDialog.Builder(context, android.R.style.Theme_DeviceDefault_Dialog_Alert);
            } else {
                builder = new android.app.AlertDialog.Builder(context);
            }

            builder.setTitle(title)
                    .setMessage(msg)
                    .setCancelable(false)
                    .setPositiveButton("UPDATE NOW", (d, which) -> {
                        d.dismiss();
                        showUpdateDownloadProgress(apkUrl);
                    })
                    .setNegativeButton("LATER", (d, which) -> d.dismiss())
                    .create()
                    .show();
        } catch (Exception e) {
            showToast("Update available: v" + remoteVersionName);
        }
    }

    private void showUpdateDownloadProgress(String apkUrl) {
        if (context instanceof Activity && ((Activity) context).isFinishing()) {
            return;
        }

        final android.app.ProgressDialog progress;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            progress = new android.app.ProgressDialog(context, android.app.AlertDialog.THEME_DEVICE_DEFAULT_DARK);
        } else {
            progress = new android.app.ProgressDialog(context);
        }
        progress.setTitle("Downloading Update");
        progress.setMessage("Preparing in-app update...");
        progress.setCancelable(false);
        try {
            progress.show();
        } catch (Exception ignored) {}

        final Activity act = (context instanceof Activity) ? (Activity) context : null;
        UpdateManager.getInstance(context).startInAppUpdate(act, apkUrl, new UpdateManager.InAppUpdateCallback() {
            @Override
            public void onProgress(int percent, long downloadedKb, long totalKb) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (progress.isShowing()) {
                        if (percent >= 0 && totalKb > 0) {
                            progress.setMessage("Downloading update... " + percent + "% (" + downloadedKb + "/" + totalKb + " KB)");
                        } else {
                            progress.setMessage("Downloading update... " + downloadedKb + " KB");
                        }
                    }
                });
            }

            @Override
            public void onStatus(String statusMsg) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (progress.isShowing()) {
                        progress.setMessage(statusMsg);
                    }
                });
            }

            @Override
            public void onPermissionRequired(java.io.File readyApk) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    try { if (progress.isShowing()) progress.dismiss(); } catch (Exception ignored) {}
                    if (act == null || act.isFinishing()) {
                        showToast("Please allow 'Install unknown apps' in Settings and retry.");
                        return;
                    }
                    new android.app.AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle("Install Permission Needed")
                            .setMessage("Allow 'Install unknown apps' for ASHU BHAI OG, then press Back and tap 'INSTALL NOW'.")
                            .setCancelable(false)
                            .setPositiveButton("OPEN SETTINGS", (dlg, w) -> {
                                dlg.dismiss();
                                UpdateManager.getInstance(context).ensureInstallPermission(act, 102);
                                new android.app.AlertDialog.Builder(act, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                                        .setTitle("Ready to Install")
                                        .setMessage("Tap 'INSTALL NOW' after enabling install permission.")
                                        .setCancelable(false)
                                        .setPositiveButton("INSTALL NOW", (d2, w2) -> {
                                            d2.dismiss();
                                            UpdateManager.getInstance(context).installPackageViaIntent(act, readyApk);
                                        })
                                        .setNegativeButton("LATER", (d2, w2) -> d2.dismiss())
                                        .show();
                            })
                            .setNegativeButton("CANCEL", (dlg, w) -> dlg.dismiss())
                            .show();
                });
            }

            @Override
            public void onInstallLaunched() {
                new Handler(Looper.getMainLooper()).post(() -> {
                    try { if (progress.isShowing()) progress.dismiss(); } catch (Exception ignored) {}
                    showToast("Installing update inside app...");
                });
            }

            @Override
            public void onError(String errorMsg) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    try { if (progress.isShowing()) progress.dismiss(); } catch (Exception ignored) {}
                    showToast("❌ " + errorMsg);
                });
            }
        });
    }
}
