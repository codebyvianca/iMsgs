import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'palettes.dart';
import 'typography.dart';

export 'palettes.dart';
export 'typography.dart';

enum DarkMode {
  system('System'),
  light('Light'),
  dark('Dark');

  const DarkMode(this.label);
  final String label;

  ThemeMode get themeMode => switch (this) {
    DarkMode.system => ThemeMode.system,
    DarkMode.light => ThemeMode.light,
    DarkMode.dark => ThemeMode.dark,
  };
}

/// Theme preferences, persisted in SharedPreferences by [ThemeSettingsNotifier].
@immutable
class ThemeSettings {
  const ThemeSettings({
    this.appleTheme = true,
    this.dynamicColor = false,
    this.palette = Palette.concept,
    this.darkMode = DarkMode.system,
    this.amoledBlack = false,
  });

  /// Calm Apple neutral ramp with an accessible single blue accent.
  final bool appleTheme;

  /// Wallpaper colour (Android 12+). Falls back to [palette] when off or unavailable.
  final bool dynamicColor;
  final Palette palette;
  final DarkMode darkMode;

  /// True-black surfaces in dark mode, for OLED panels.
  final bool amoledBlack;

  ThemeSettings copyWith({
    bool? appleTheme,
    bool? dynamicColor,
    Palette? palette,
    DarkMode? darkMode,
    bool? amoledBlack,
  }) => ThemeSettings(
    appleTheme: appleTheme ?? this.appleTheme,
    dynamicColor: dynamicColor ?? this.dynamicColor,
    palette: palette ?? this.palette,
    darkMode: darkMode ?? this.darkMode,
    amoledBlack: amoledBlack ?? this.amoledBlack,
  );
}

class ThemeSettingsNotifier extends ValueNotifier<ThemeSettings> {
  ThemeSettingsNotifier._(super.value, this._prefs);

  final SharedPreferences _prefs;

  // `theme_mode` predates this class; the key and its values are kept so upgrades keep the choice.
  static const _kMode = 'theme_mode';
  static const _kApple = 'theme_apple_default';
  static const _kDynamic = 'theme_dynamic_color';
  static const _kPalette = 'theme_palette';
  static const _kAmoled = 'theme_amoled_black';

  static Future<ThemeSettingsNotifier> create() async {
    final prefs = await SharedPreferences.getInstance();
    final mode = switch (prefs.getString(_kMode)) {
      'light' => DarkMode.light,
      'dark' => DarkMode.dark,
      _ => DarkMode.system,
    };
    final palette = Palette.values.firstWhere(
      (p) => p.name == prefs.getString(_kPalette),
      orElse: () => Palette.concept,
    );
    return ThemeSettingsNotifier._(
      ThemeSettings(
        appleTheme: prefs.getBool(_kApple) ?? true,
        darkMode: mode,
        palette: palette,
        dynamicColor: prefs.getBool(_kDynamic) ?? false,
        amoledBlack: prefs.getBool(_kAmoled) ?? false,
      ),
      prefs,
    );
  }

  Future<void> update(ThemeSettings next) async {
    value = next;
    await Future.wait([
      _prefs.setString(_kMode, next.darkMode.name),
      _prefs.setBool(_kApple, next.appleTheme),
      _prefs.setBool(_kDynamic, next.dynamicColor),
      _prefs.setString(_kPalette, next.palette.name),
      _prefs.setBool(_kAmoled, next.amoledBlack),
    ]);
  }
}

/// Calm Apple-style neutral ColorScheme inspired by `safari-for-android`'s `SafariTheme.kt`,
/// with light/dark ink roles tuned so every text/surface pair meets WCAG >= 4.5:1.
ColorScheme appleNeutralScheme(bool dark) => dark
    ? const ColorScheme(
        brightness: Brightness.dark,
        primary: Color(0xFF4DA3FF),
        onPrimary: Color(0xFF071321),
        primaryContainer: Color(0xFF122D4A),
        onPrimaryContainer: Color(0xFFB5D9FF),
        inversePrimary: Color(0xFF0062CC),
        secondary: Color(0xFFAEAEB2),
        onSecondary: Color(0xFF1C1C1E),
        secondaryContainer: Color(0xFF2C2C2E),
        onSecondaryContainer: Color(0xFFF2F2F7),
        tertiary: Color(0xFF34C759),
        onTertiary: Color(0xFF04240C),
        tertiaryContainer: Color(0xFF11331C),
        onTertiaryContainer: Color(0xFF9FF2B4),
        error: Color(0xFFFF6961),
        onError: Color(0xFF320300),
        errorContainer: Color(0xFF441412),
        onErrorContainer: Color(0xFFFFDAD6),
        surface: Color(0xFF000000),
        onSurface: Color(0xFFFFFFFF),
        onSurfaceVariant: Color(0xFFAEAEB2),
        surfaceDim: Color(0xFF000000),
        surfaceBright: Color(0xFF2C2C2E),
        surfaceContainerLowest: Color(0xFF000000),
        surfaceContainerLow: Color(0xFF1C1C1E),
        surfaceContainer: Color(0xFF1C1C1E),
        surfaceContainerHigh: Color(0xFF2C2C2E),
        surfaceContainerHighest: Color(0xFF3A3A3C),
        outline: Color(0xFF636366),
        outlineVariant: Color(0xFF38383A),
        inverseSurface: Color(0xFFF2F2F7),
        onInverseSurface: Color(0xFF000000),
        scrim: Color(0xFF000000),
      )
    : const ColorScheme(
        brightness: Brightness.light,
        primary: Color(0xFF0062CC),
        onPrimary: Color(0xFFFFFFFF),
        primaryContainer: Color(0xFFDDEBFD),
        onPrimaryContainer: Color(0xFF002F6C),
        inversePrimary: Color(0xFF4DA3FF),
        secondary: Color(0xFF545458),
        onSecondary: Color(0xFFFFFFFF),
        secondaryContainer: Color(0xFFE8E8ED),
        onSecondaryContainer: Color(0xFF1C1C1E),
        tertiary: Color(0xFF1B7A37),
        onTertiary: Color(0xFFFFFFFF),
        tertiaryContainer: Color(0xFFE2F4E7),
        onTertiaryContainer: Color(0xFF0A3B18),
        error: Color(0xFFC91D16),
        onError: Color(0xFFFFFFFF),
        errorContainer: Color(0xFFFFE5E3),
        onErrorContainer: Color(0xFF5C0B08),
        surface: Color(0xFFFFFFFF),
        onSurface: Color(0xFF000000),
        onSurfaceVariant: Color(0xFF5A5A60),
        surfaceDim: Color(0xFFE5E5EA),
        surfaceBright: Color(0xFFFFFFFF),
        surfaceContainerLowest: Color(0xFFFFFFFF),
        surfaceContainerLow: Color(0xFFF2F2F7),
        surfaceContainer: Color(0xFFECECF1),
        surfaceContainerHigh: Color(0xFFE5E5EA),
        surfaceContainerHighest: Color(0xFFDCDCE2),
        outline: Color(0xFF8E8E93),
        outlineVariant: Color(0xFFC6C6C8),
        inverseSurface: Color(0xFF1C1C1E),
        onInverseSurface: Color(0xFFFFFFFF),
        scrim: Color(0xFF000000),
      );

/// Resolves the scheme for one brightness: Apple neutral default, else wallpaper scheme when
/// enabled and available, otherwise the chosen preset.
ColorScheme resolveScheme({required ThemeSettings settings, required bool dark, ColorScheme? wallpaper}) {
  final base = settings.appleTheme
      ? appleNeutralScheme(dark)
      : (settings.dynamicColor && wallpaper != null)
      ? wallpaper
      : settings.palette.scheme(dark);
  return (dark && settings.amoledBlack) ? base.toAmoledBlack() : base;
}

extension AmoledScheme on ColorScheme {
  /// True-black variant of a dark scheme. Accent roles and the upper containers are untouched, so
  /// tiles on `surfaceContainer` gain separation rather than flattening.
  ColorScheme toAmoledBlack() => copyWith(
    surface: Colors.black,
    surfaceDim: Colors.black,
    surfaceContainerLowest: Colors.black,
    surfaceContainerLow: const Color(0xFF0A0A0A),
    surfaceContainer: const Color(0xFF141018),
    scrim: Colors.black,
  );
}

ThemeData buildExpressiveTheme(ColorScheme scheme) {
  final dark = scheme.brightness == Brightness.dark;
  final text = expressiveTextTheme().apply(bodyColor: scheme.onSurface, displayColor: scheme.onSurface);
  final type = ExpressiveType.standard();
  return ThemeData(
    useMaterial3: true,
    colorScheme: scheme,
    fontFamily: kFontFamily,
    textTheme: text,
    scaffoldBackgroundColor: scheme.surface,
    canvasColor: scheme.surface,
    extensions: [type],
    // Every tappable surface uses LuminousElastic instead of an ink ripple.
    splashFactory: NoSplash.splashFactory,
    highlightColor: Colors.transparent,
    splashColor: Colors.transparent,
    pageTransitionsTheme: const PageTransitionsTheme(
      builders: {TargetPlatform.android: PredictiveBackPageTransitionsBuilder()},
    ),
    appBarTheme: AppBarTheme(
      backgroundColor: scheme.surface,
      surfaceTintColor: Colors.transparent,
      elevation: 0,
      systemOverlayStyle: overlayStyleFor(dark),
    ),
    bottomSheetTheme: BottomSheetThemeData(
      backgroundColor: scheme.surfaceContainerLow,
      surfaceTintColor: Colors.transparent,
      modalBackgroundColor: scheme.surfaceContainerLow,
      shape: const RoundedRectangleBorder(borderRadius: BorderRadius.vertical(top: Radius.circular(32))),
      showDragHandle: false,
      clipBehavior: Clip.antiAlias,
    ),
    dialogTheme: DialogThemeData(
      backgroundColor: scheme.surfaceContainerHigh,
      surfaceTintColor: Colors.transparent,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(28)),
      titleTextStyle: type.headlineSmallEmphasized.copyWith(color: scheme.onSurface),
      contentTextStyle: text.bodyLarge?.copyWith(color: scheme.onSurfaceVariant),
    ),
    snackBarTheme: SnackBarThemeData(
      behavior: SnackBarBehavior.floating,
      backgroundColor: scheme.inverseSurface,
      contentTextStyle: text.bodyMedium?.copyWith(color: scheme.onInverseSurface),
      actionTextColor: scheme.inversePrimary,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
      elevation: 0,
    ),
    textSelectionTheme: TextSelectionThemeData(
      cursorColor: scheme.primary,
      selectionColor: scheme.primary.withValues(alpha: .28),
      selectionHandleColor: scheme.primary,
    ),
    switchTheme: SwitchThemeData(
      thumbColor: WidgetStateProperty.resolveWith((s) => Colors.white),
      trackColor: WidgetStateProperty.resolveWith(
        (s) => s.contains(WidgetState.selected) ? scheme.tertiary : scheme.surfaceContainerHighest,
      ),
      trackOutlineColor: WidgetStateProperty.all(Colors.transparent),
    ),
    radioTheme: RadioThemeData(
      fillColor: WidgetStateProperty.resolveWith(
        (s) => s.contains(WidgetState.selected) ? scheme.primary : scheme.onSurfaceVariant,
      ),
    ),
    textButtonTheme: TextButtonThemeData(style: TextButton.styleFrom(textStyle: type.labelLargeEmphasized)),
  );
}

SystemUiOverlayStyle overlayStyleFor(bool dark) => SystemUiOverlayStyle(
  statusBarColor: Colors.transparent,
  systemNavigationBarColor: Colors.transparent,
  systemNavigationBarDividerColor: Colors.transparent,
  systemNavigationBarContrastEnforced: false,
  statusBarIconBrightness: dark ? Brightness.light : Brightness.dark,
  statusBarBrightness: dark ? Brightness.dark : Brightness.light,
  systemNavigationBarIconBrightness: dark ? Brightness.light : Brightness.dark,
);

extension ExpressiveContext on BuildContext {
  ColorScheme get colors => Theme.of(this).colorScheme;
  TextTheme get text => Theme.of(this).textTheme;
  ExpressiveType get type => Theme.of(this).extension<ExpressiveType>()!;

  /// Effective dark-ness, respecting the in-app override (unlike the platform brightness).
  bool get isAppDark => Theme.of(this).brightness == Brightness.dark;

  /// Card/group background: surfaceContainer in dark, surfaceContainerLow in light.
  Color get groupContainer => isAppDark ? colors.surfaceContainer : colors.surfaceContainerLow;
}
