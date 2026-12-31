import 'dart:ui' show ImageFilter;

import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:msgs/services/wallpaper/wallpaper_colors.dart';

import 'expressive_dock.dart' show kDockReserve;
import 'glass.dart';
import 'motion.dart';
import 'shapes.dart';
import 'theme/expressive_theme.dart';

/*
 * The shared Material 3 Expressive building blocks. Every screen is assembled from these, so a
 * change to a radius or a colour role reaches the whole app at once.
 *
 * Ported from Expressive Clock (github.com/samuelbeckman/expressive-clock), itself a fork of
 * Material Clock by Rayane Bouafia. MIT.
 */

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Headers
// ─────────────────────────────────────────────────────────────────────────────────────────────

/// Big screen title (displayMediumEmphasized) + a primary titleLargeEmphasized subtitle. The title
/// springs vertically when it changes.
class ScreenHeader extends StatelessWidget {
  const ScreenHeader({super.key, required this.title, this.subtitle, this.trailing = const []});

  final String title;
  final String? subtitle;
  final List<Widget> trailing;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(left: 8, bottom: 4),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                _SpringSwitcher(
                  child: FittedBox(
                    key: ValueKey(title),
                    fit: BoxFit.scaleDown,
                    alignment: Alignment.centerLeft,
                    child: Text(
                      title,
                      maxLines: 1,
                      style: context.type.displayMediumEmphasized.copyWith(color: context.colors.onSurface),
                    ),
                  ),
                ),
                if (subtitle != null)
                  AnimatedSwitcher(
                    duration: Motion.colour,
                    child: Text(
                      subtitle!,
                      key: ValueKey(subtitle),
                      style: context.type.titleLargeEmphasized.copyWith(color: context.colors.primary),
                    ),
                  ),
              ],
            ),
          ),
          for (var i = 0; i < trailing.length; i++) ...[if (i > 0) const SizedBox(width: 8), trailing[i]],
        ],
      ),
    );
  }
}

class _SpringSwitcher extends StatelessWidget {
  const _SpringSwitcher({required this.child});
  final Widget child;

  static final _curve = SpringCurve(Motion.titleChange);

  @override
  Widget build(BuildContext context) {
    if (Motion.reduced(context)) {
      return AnimatedSwitcher(
        duration: const Duration(milliseconds: 120),
        layoutBuilder: (current, previous) => Stack(alignment: Alignment.centerLeft, children: [...previous, ?current]),
        child: child,
      );
    }
    return AnimatedSwitcher(
      duration: _curve.settleDuration,
      // Keep the shared animation normalized to [0, 1] so Interval never asserts on spring overshoot.
      switchInCurve: Curves.linear,
      switchOutCurve: Curves.easeIn,
      layoutBuilder: (current, previous) => Stack(alignment: Alignment.centerLeft, children: [...previous, ?current]),
      transitionBuilder: (child, anim) {
        final incoming = child.key == this.child.key;
        final slideAnim = incoming ? CurvedAnimation(parent: anim, curve: _curve) : anim;
        return FadeTransition(
          opacity: CurvedAnimation(parent: anim, curve: const Interval(0, .5)),
          child: SlideTransition(
            position: Tween(begin: Offset(0, incoming ? .45 : -.45), end: Offset.zero).animate(slideAnim),
            child: child,
          ),
        );
      },
      child: child,
    );
  }
}

/// A circle with an icon (prev/next, small actions). primaryContainer by default.
class RoundTonalButton extends StatelessWidget {
  const RoundTonalButton({
    super.key,
    required this.icon,
    required this.label,
    required this.onTap,
    this.size = 48,
    this.container,
    this.content,
  });

  final IconData icon;
  final String label;
  final VoidCallback? onTap;
  final double size;
  final Color? container;
  final Color? content;

  @override
  Widget build(BuildContext context) {
    return Tooltip(
      message: label,
      child: LuminousElastic.small(
        onTap: onTap,
        semanticLabel: label,
        child: AnimatedContainer(
          duration: Motion.colour,
          width: size,
          height: size,
          decoration: ShapeDecoration(shape: Shapes.circle, color: container ?? context.colors.primaryContainer),
          child: Icon(icon, color: content ?? context.colors.onPrimaryContainer, size: (size * .5).clamp(16, 24)),
        ),
      ),
    );
  }
}

/// Sub-page top bar: 52dp tonal back circle + headlineLargeEmphasized title.
class BackTitleBar extends StatelessWidget {
  const BackTitleBar({super.key, required this.title, required this.onBack});

  final String title;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
    child: Row(
      children: [
        RoundTonalButton(icon: Icons.arrow_back_rounded, label: 'Back', onTap: onBack, size: 52),
        const SizedBox(width: 18),
        Expanded(
          child: Text(
            title,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: context.type.headlineLargeEmphasized.copyWith(color: context.colors.onSurface),
          ),
        ),
      ],
    ),
  );
}

/// Floating circular glass icon button for top chrome (matches the bottom dock's Liquid Glass).
class GlassRoundButton extends StatelessWidget {
  const GlassRoundButton({
    super.key,
    required this.icon,
    required this.label,
    required this.onTap,
    this.size = 44,
  });

  final IconData icon;
  final String label;
  final VoidCallback? onTap;
  final double size;

  @override
  Widget build(BuildContext context) {
    final dark = context.isAppDark;
    final tint = dark ? const Color(0xFF1F1F22).withValues(alpha: .56) : Colors.white.withValues(alpha: .64);
    final fg = dark ? Colors.white : context.colors.onSurface;
    return Tooltip(
      message: label,
      child: ConstrainedBox(
        constraints: const BoxConstraints(minWidth: 48, minHeight: 48),
        child: Center(
          child: LuminousElastic.small(
            onTap: onTap,
            semanticLabel: label,
            child: Glass(
              shape: Shapes.circle,
              tint: tint,
              borderAlpha: .94,
              shadowElevation: 10,
              child: SizedBox.square(
                dimension: size,
                child: Icon(icon, color: fg, size: (size * .48).clamp(18, 22)),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

/// Section heading inside a list: calm Apple section caption.
class SectionHeading extends StatelessWidget {
  const SectionHeading(this.text, {super.key});
  final String text;

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.fromLTRB(4, 18, 4, 8),
    child: Text(
      text.toUpperCase(),
      style: context.type.labelMediumEmphasized.copyWith(
        color: context.colors.onSurfaceVariant,
        letterSpacing: 0.6,
      ),
    ),
  );
}

/// Soft frosted status-bar strip inspired by `safari-for-android`'s `TopBlur.kt`: blurs content
/// scrolling under the clock and fades smoothly into the canvas with no hard divider line.
class StatusBarFade extends StatelessWidget {
  const StatusBarFade({super.key});

  @override
  Widget build(BuildContext context) {
    final top = MediaQuery.paddingOf(context).top;
    final bg = context.colors.surface;
    final height = top + 16;
    if (MediaQuery.highContrastOf(context)) {
      return IgnorePointer(
        child: Container(
          height: height,
          decoration: BoxDecoration(
            gradient: LinearGradient(
              begin: Alignment.topCenter,
              end: Alignment.bottomCenter,
              colors: [bg, bg.withValues(alpha: 0)],
            ),
          ),
        ),
      );
    }
    return IgnorePointer(
      child: ShaderMask(
        blendMode: BlendMode.dstIn,
        shaderCallback: (rect) => const LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [Colors.black, Colors.black, Colors.transparent],
          stops: [0.0, 0.62, 1.0],
        ).createShader(rect),
        child: ClipRect(
          child: BackdropFilter(
            filter: ImageFilter.blur(sigmaX: 16, sigmaY: 16),
            child: Container(
              height: height,
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  begin: Alignment.topCenter,
                  end: Alignment.bottomCenter,
                  colors: [bg.withValues(alpha: .82), bg.withValues(alpha: .46)],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Sheets
// ─────────────────────────────────────────────────────────────────────────────────────────────

/// Opens a bottom sheet with the 32dp top shape, fully expanded.
Future<T?> showExpressiveSheet<T>(BuildContext context, {required WidgetBuilder builder, bool fullHeight = false}) {
  return showModalBottomSheet<T>(
    context: context,
    isScrollControlled: true,
    useSafeArea: true,
    shape: Shapes.sheet,
    backgroundColor: context.colors.surfaceContainerLow,
    builder: (ctx) {
      final content = Padding(
        padding: EdgeInsets.only(bottom: MediaQuery.viewInsetsOf(ctx).bottom),
        child: SafeArea(top: false, child: builder(ctx)),
      );
      return fullHeight ? SizedBox(height: MediaQuery.sizeOf(ctx).height * .92, child: content) : content;
    },
  );
}

/// Cancel / Save style pill for sheet headers.
class SheetHeaderButton extends StatelessWidget {
  const SheetHeaderButton({
    super.key,
    required this.text,
    required this.onTap,
    this.primary = false,
    this.icon,
    this.enabled = true,
  });

  final String text;
  final VoidCallback onTap;
  final bool primary;
  final IconData? icon;
  final bool enabled;

  @override
  Widget build(BuildContext context) {
    final c = context.colors;
    final bg = !enabled
        ? c.onSurface.withValues(alpha: .10)
        : primary
        ? c.primary
        : c.primaryContainer.withValues(alpha: .70);
    final fg = !enabled
        ? c.onSurface.withValues(alpha: .38)
        : primary
        ? c.onPrimary
        : c.onPrimaryContainer;
    return LuminousElastic(
      shape: Shapes.pill,
      enabled: enabled,
      onTap: enabled ? onTap : null,
      child: AnimatedContainer(
        duration: Motion.colour,
        height: 46,
        padding: const EdgeInsets.symmetric(horizontal: 16),
        decoration: ShapeDecoration(shape: Shapes.pill, color: bg),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            if (icon != null) ...[Icon(icon, size: 18, color: fg), const SizedBox(width: 6)],
            Text(text, style: context.type.labelLargeEmphasized.copyWith(color: fg)),
          ],
        ),
      ),
    );
  }
}

/// Header row for create/edit sheets: [leading] · title · [trailing].
class SheetHeader extends StatelessWidget {
  const SheetHeader({super.key, required this.title, this.leading, this.trailing});

  final String title;
  final Widget? leading;
  final Widget? trailing;

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.fromLTRB(16, 20, 16, 12),
    child: Row(
      children: [
        leading ?? const SizedBox(width: 46),
        Expanded(
          child: Text(
            title,
            textAlign: TextAlign.center,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: context.type.titleLargeEmphasized.copyWith(color: context.colors.onSurface),
          ),
        ),
        trailing ?? const SizedBox(width: 46),
      ],
    ),
  );
}

/// A rounded group inside a sheet: surfaceContainerHigh, 26dp.
class SheetGroup extends StatelessWidget {
  const SheetGroup({super.key, required this.children, this.color});

  final List<Widget> children;
  final Color? color;

  @override
  Widget build(BuildContext context) => Container(
    width: double.infinity,
    padding: const EdgeInsets.symmetric(vertical: 6),
    decoration: ShapeDecoration(shape: Shapes.sheetGroup, color: color ?? context.colors.surfaceContainerHigh),
    child: Column(mainAxisSize: MainAxisSize.min, children: children),
  );
}

/// The badge + headline at the top of a details sheet.
class DetailsHeader extends StatelessWidget {
  const DetailsHeader({super.key, required this.badge, required this.title, this.subtitle});

  final Widget badge;
  final String title;
  final String? subtitle;

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.fromLTRB(24, 28, 24, 18),
    child: Row(
      children: [
        badge,
        const SizedBox(width: 16),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                title,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
                style: context.type.headlineMediumEmphasized.copyWith(color: context.colors.onSurface),
              ),
              if (subtitle != null)
                Text(
                  subtitle!,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: context.text.bodyLarge?.copyWith(color: context.colors.onSurfaceVariant),
                ),
            ],
          ),
        ),
      ],
    ),
  );
}

/// 44dp primaryContainer pill showing a value.
class ValuePill extends StatelessWidget {
  const ValuePill({super.key, required this.text, required this.onTap});

  final String text;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => LuminousElastic.small(
    shape: Shapes.pill,
    onTap: onTap,
    child: Container(
      height: 44,
      padding: const EdgeInsets.symmetric(horizontal: 14),
      decoration: ShapeDecoration(shape: Shapes.pill, color: context.colors.primaryContainer),
      child: Center(
        widthFactor: 1,
        child: Text(text, style: context.type.labelLargeEmphasized.copyWith(color: context.colors.onPrimaryContainer)),
      ),
    ),
  );
}

/// Full-width 60dp primary action.
class BigActionButton extends StatelessWidget {
  const BigActionButton({
    super.key,
    required this.text,
    required this.onTap,
    this.container,
    this.content,
    this.icon,
    this.loading = false,
  });

  final String text;
  final VoidCallback? onTap;
  final Color? container;
  final Color? content;
  final IconData? icon;
  final bool loading;

  @override
  Widget build(BuildContext context) {
    final bg = container ?? context.colors.primary;
    final fg = content ?? context.colors.onPrimary;
    return LuminousElastic(
      shape: Shapes.cta,
      maxStretch: .04,
      enabled: onTap != null && !loading,
      onTap: loading ? null : onTap,
      child: AnimatedContainer(
        duration: Motion.colour,
        height: 60,
        decoration: ShapeDecoration(shape: Shapes.cta, color: bg),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            if (loading)
              ExpressiveLoadingIndicator(size: 28, color: fg)
            else ...[
              if (icon != null) ...[Icon(icon, color: fg), const SizedBox(width: 8)],
              Text(text, style: context.type.titleMediumEmphasized.copyWith(color: fg)),
            ],
          ],
        ),
      ),
    );
  }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Settings rows
// ─────────────────────────────────────────────────────────────────────────────────────────────

/// A titled group card: 28dp corners, UPPERCASE labelLargeEmphasized onSurfaceVariant heading.
class SettingsCard extends StatelessWidget {
  const SettingsCard({super.key, this.title, required this.children});

  final String? title;
  final List<Widget> children;

  @override
  Widget build(BuildContext context) => Container(
    width: double.infinity,
    padding: EdgeInsets.only(top: title != null ? 18 : 8, bottom: 8),
    decoration: ShapeDecoration(shape: Shapes.group, color: context.groupContainer),
    child: Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (title != null) ...[
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 4),
            child: Text(
              title!.toUpperCase(),
              style: context.type.labelLargeEmphasized.copyWith(color: context.colors.onSurfaceVariant),
            ),
          ),
          const SizedBox(height: 4),
        ],
        ...children,
      ],
    ),
  );
}

/// 46dp, 15dp-corner icon chip. primaryContainer in light, primary in dark.
class SettingIcon extends StatelessWidget {
  const SettingIcon(this.icon, {super.key, this.tint});

  final IconData icon;
  final Color? tint;

  @override
  Widget build(BuildContext context) {
    final dark = context.isAppDark;
    final c = context.colors;
    final bg = tint?.withValues(alpha: dark ? .9 : .22) ?? (dark ? c.primary : c.primaryContainer);
    final fg = tint != null
        ? (dark ? (ThemeData.estimateBrightnessForColor(tint!) == Brightness.dark ? c.surface : c.onSurface) : tint!)
        : (dark ? c.onPrimary : c.onPrimaryContainer);
    return Container(
      width: 46,
      height: 46,
      decoration: ShapeDecoration(shape: Shapes.chip, color: bg),
      child: Icon(icon, size: 23, color: fg),
    );
  }
}

class _RowShell extends StatelessWidget {
  const _RowShell({required this.onTap, required this.children});
  final VoidCallback? onTap;
  final List<Widget> children;

  @override
  Widget build(BuildContext context) => LuminousElastic(
    shape: Shapes.row,
    maxStretch: .03,
    maxTranslate: 1.2,
    onTap: onTap,
    child: Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      child: Row(children: children),
    ),
  );
}

class _RowText extends StatelessWidget {
  const _RowText(this.title, this.subtitle, {this.titleColor});
  final String title;
  final String? subtitle;
  final Color? titleColor;

  @override
  Widget build(BuildContext context) => Expanded(
    child: Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(title, style: context.text.titleMedium?.copyWith(color: titleColor ?? context.colors.onSurface)),
        if (subtitle != null)
          Text(subtitle!, style: context.text.bodyMedium?.copyWith(color: context.colors.onSurfaceVariant)),
      ],
    ),
  );
}

/// Row that navigates/opens a picker. Chevron, or a tonal value pill if [trailing] is set.
class SettingsNavigateRow extends StatelessWidget {
  const SettingsNavigateRow({
    super.key,
    required this.icon,
    required this.title,
    this.subtitle,
    this.trailing,
    this.iconTint,
    required this.onTap,
  });

  final IconData icon;
  final String title;
  final String? subtitle;
  final String? trailing;
  final Color? iconTint;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => _RowShell(
    onTap: onTap,
    children: [
      SettingIcon(icon, tint: iconTint),
      const SizedBox(width: 14),
      _RowText(title, subtitle),
      const SizedBox(width: 12),
      if (trailing != null)
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
          decoration: ShapeDecoration(shape: Shapes.pill, color: context.colors.surfaceContainerHigh),
          child: Text(trailing!, style: context.text.labelLarge?.copyWith(color: context.colors.onSurface)),
        )
      else
        Icon(Icons.chevron_right_rounded, color: context.colors.onSurfaceVariant.withValues(alpha: .7)),
    ],
  );
}

/// Whole-row toggle with a trailing Switch.
class SettingsSwitchRow extends StatelessWidget {
  const SettingsSwitchRow({
    super.key,
    required this.icon,
    required this.title,
    this.subtitle,
    required this.value,
    required this.onChanged,
  });

  final IconData icon;
  final String title;
  final String? subtitle;
  final bool value;
  final ValueChanged<bool> onChanged;

  @override
  Widget build(BuildContext context) => _RowShell(
    onTap: () => onChanged(!value),
    children: [
      SettingIcon(icon),
      const SizedBox(width: 14),
      _RowText(title, subtitle),
      Switch(value: value, onChanged: onChanged),
    ],
  );
}

/// An action row inside a [SheetGroup]. [destructive] uses the error roles.
class SheetActionRow extends StatelessWidget {
  const SheetActionRow({
    super.key,
    required this.icon,
    required this.title,
    this.subtitle,
    required this.onTap,
    this.destructive = false,
  });

  final IconData icon;
  final String title;
  final String? subtitle;
  final VoidCallback onTap;
  final bool destructive;

  @override
  Widget build(BuildContext context) {
    final c = context.colors;
    return _RowShell(
      onTap: onTap,
      children: [
        if (destructive)
          Container(
            width: 46,
            height: 46,
            decoration: ShapeDecoration(shape: Shapes.chip, color: c.errorContainer),
            child: Icon(icon, size: 23, color: c.onErrorContainer),
          )
        else
          SettingIcon(icon),
        const SizedBox(width: 14),
        _RowText(title, subtitle, titleColor: destructive ? c.error : null),
      ],
    );
  }
}

/// Crisp 0.5dp Apple hairline between rows, inset to the text column (76dp).
class SettingsDivider extends StatelessWidget {
  const SettingsDivider({super.key});

  @override
  Widget build(BuildContext context) => Container(
    margin: const EdgeInsets.only(left: 76, right: 0),
    height: 0.5,
    color: context.colors.outlineVariant.withValues(alpha: .65),
  );
}

/// Radio-list dialog for short mutually exclusive choices.
Future<T?> showChoicePicker<T>(
  BuildContext context, {
  required String title,
  required T value,
  required List<T> options,
  required String Function(T) label,
}) {
  return showDialog<T>(
    context: context,
    builder: (ctx) => AlertDialog(
      title: Text(title),
      contentPadding: const EdgeInsets.fromLTRB(12, 16, 12, 0),
      content: RadioGroup<T>(
        groupValue: value,
        onChanged: (v) => Navigator.pop(ctx, v),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final o in options)
              LuminousElastic(
                shape: Shapes.r(16),
                maxStretch: .03,
                onTap: () => Navigator.pop(ctx, o),
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                  child: Row(
                    children: [
                      Radio<T>(value: o),
                      const SizedBox(width: 8),
                      Text(label(o), style: ctx.text.bodyLarge),
                    ],
                  ),
                ),
              ),
          ],
        ),
      ),
      actions: [SheetHeaderButton(text: 'Cancel', onTap: () => Navigator.pop(ctx))],
    ),
  );
}

/// Confirmation dialog. Returns true when confirmed.
Future<bool> showConfirmDialog(
  BuildContext context, {
  required String title,
  required String message,
  required String confirmLabel,
  IconData icon = Icons.delete_outline_rounded,
  bool destructive = true,
}) async {
  final result = await showDialog<bool>(
    context: context,
    builder: (ctx) {
      final c = ctx.colors;
      return AlertDialog(
        icon: Center(
          child: ShapeBox(
            size: 56,
            shape: Shapes.circle,
            color: destructive ? c.errorContainer : c.primaryContainer,
            child: Icon(icon, color: destructive ? c.onErrorContainer : c.onPrimaryContainer),
          ),
        ),
        title: Text(title, textAlign: TextAlign.center),
        content: Text(message, textAlign: TextAlign.center),
        actionsPadding: const EdgeInsets.fromLTRB(20, 8, 20, 20),
        // One row of two equal pills. Passing them as separate actions let the wide confirm pill
        // overflow the bar, which then stacked the buttons vertically.
        actions: [
          Row(
            children: [
              Expanded(
                child: _DialogPill(
                  label: 'Cancel',
                  color: c.surfaceContainerHighest,
                  textColor: c.onSurface,
                  onTap: () => Navigator.pop(ctx, false),
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _DialogPill(
                  label: confirmLabel,
                  color: destructive ? c.error : c.primary,
                  textColor: destructive ? c.onError : c.onPrimary,
                  onTap: () => Navigator.pop(ctx, true),
                ),
              ),
            ],
          ),
        ],
      );
    },
  );
  return result ?? false;
}

class _DialogPill extends StatelessWidget {
  const _DialogPill({required this.label, required this.color, required this.textColor, required this.onTap});

  final String label;
  final Color color;
  final Color textColor;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) => LuminousElastic(
    shape: Shapes.pill,
    maxStretch: .05,
    onTap: onTap,
    child: Container(
      height: 48,
      decoration: ShapeDecoration(shape: Shapes.pill, color: color),
      child: Center(
        child: Text(label, style: context.type.labelLargeEmphasized.copyWith(color: textColor)),
      ),
    ),
  );
}

/// "Colour theme" row: Apple neutral + Wallpaper + palette swatches (clean circular dots).
class PalettePickerRow extends StatelessWidget {
  const PalettePickerRow({
    super.key,
    required this.appleTheme,
    required this.dynamicColor,
    required this.selected,
    required this.onApple,
    required this.onDynamic,
    required this.onSelect,
  });

  final bool appleTheme;
  final bool dynamicColor;
  final Palette selected;
  final VoidCallback onApple;
  final VoidCallback onDynamic;
  final ValueChanged<Palette> onSelect;

  @override
  Widget build(BuildContext context) {
    final dark = context.isAppDark;
    final wallpaper = context.watch<WallpaperSchemes>().of(dark);
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 12),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                const SettingIcon(Icons.palette_outlined),
                const SizedBox(width: 14),
                const _RowText('Colour theme', 'Personalise the look of the app'),
              ],
            ),
          ),
          const SizedBox(height: 12),
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 76),
            child: Row(
              children: [
                _Swatch('Default', appleNeutralScheme(dark).primary, appleTheme, onApple),
                if (wallpaper != null) _Swatch('Wallpaper', wallpaper.primary, !appleTheme && dynamicColor, onDynamic),
                for (final p in Palette.values)
                  _Swatch(
                    p.displayName,
                    p.scheme(dark).primary,
                    !appleTheme && !(dynamicColor && wallpaper != null) && p == selected,
                    () => onSelect(p),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _Swatch extends StatelessWidget {
  const _Swatch(this.name, this.color, this.selected, this.onTap);
  final String name;
  final Color color;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final onColor = ThemeData.estimateBrightnessForColor(color) == Brightness.dark ? Colors.white : Colors.black;
    return Padding(
      padding: const EdgeInsets.only(right: 12),
      child: SizedBox(
        width: 64,
        child: Column(
          children: [
            LuminousElastic.small(
              onTap: onTap,
              semanticLabel: '$name theme${selected ? ', selected' : ''}',
              child: AnimatedContainer(
                duration: Motion.colour,
                width: 48,
                height: 48,
                decoration: ShapeDecoration(
                  color: color,
                  shape: CircleBorder(
                    side: selected
                        ? BorderSide(color: context.colors.onSurface, width: 2)
                        : BorderSide(color: context.colors.outlineVariant.withValues(alpha: .4), width: 0.75),
                  ),
                ),
                child: selected ? Icon(Icons.check_rounded, color: onColor, size: 22) : null,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              name,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: context.text.labelMedium?.copyWith(color: context.colors.onSurface),
            ),
          ],
        ),
      ),
    );
  }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Content tiles
// ─────────────────────────────────────────────────────────────────────────────────────────────

/// The default list item: 24dp tonal tile, 6dp accent pill, titleMediumEmphasized title.
class AccentTile extends StatelessWidget {
  const AccentTile({super.key, required this.title, this.supporting, required this.accent, this.onTap, this.trailing});

  final String title;
  final String? supporting;
  final Color accent;
  final VoidCallback? onTap;
  final Widget? trailing;

  @override
  Widget build(BuildContext context) => LuminousElastic.tile(
    onTap: onTap,
    child: Container(
      padding: const EdgeInsets.fromLTRB(14, 14, 18, 14),
      decoration: ShapeDecoration(
        color: context.groupContainer.withValues(alpha: .94),
        shape: Shapes.tile.copyWith(
          side: BorderSide(color: context.colors.outlineVariant.withValues(alpha: .35), width: 1.25),
        ),
      ),
      child: Row(
        children: [
          Container(
            width: 6,
            height: 44,
            decoration: ShapeDecoration(shape: const StadiumBorder(), color: accent),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: context.type.titleMediumEmphasized.copyWith(color: context.colors.onSurface),
                ),
                if (supporting != null)
                  Text(supporting!, style: context.text.bodyMedium?.copyWith(color: context.colors.onSurfaceVariant)),
              ],
            ),
          ),
          ?trailing,
        ],
      ),
    ),
  );
}

/// Outlined empty state with an expressive badge and an optional tonal action pill.
class EmptyStateCard extends StatelessWidget {
  const EmptyStateCard({super.key, required this.icon, required this.text, this.actionLabel, this.onAction});

  final IconData icon;
  final String text;
  final String? actionLabel;
  final VoidCallback? onAction;

  @override
  Widget build(BuildContext context) => Container(
    width: double.infinity,
    padding: const EdgeInsets.all(24),
    decoration: ShapeDecoration(
      shape: Shapes.tile.copyWith(
        side: BorderSide(color: context.colors.outlineVariant.withValues(alpha: .6), width: 1.25),
      ),
    ),
    child: Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        ShapeBox(
          size: 64,
          shape: Shapes.circle,
          color: context.colors.surfaceContainerHigh,
          child: Icon(icon, size: 28, color: context.colors.onSurfaceVariant),
        ),
        const SizedBox(height: 16),
        Text(
          text,
          textAlign: TextAlign.center,
          style: context.text.bodyLarge?.copyWith(color: context.colors.onSurfaceVariant),
        ),
        if (actionLabel != null && onAction != null) ...[
          const SizedBox(height: 14),
          SheetHeaderButton(text: actionLabel!, onTap: onAction!),
        ],
      ],
    ),
  );
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Feedback
// ─────────────────────────────────────────────────────────────────────────────────────────────

/// Calm circular loading indicator. Renders statically when the platform disables animations.
class ExpressiveLoadingIndicator extends StatelessWidget {
  const ExpressiveLoadingIndicator({super.key, this.size = 48, this.color, this.contained = false});

  final double size;
  final Color? color;

  /// Draws it on a subtle circular container.
  final bool contained;

  @override
  Widget build(BuildContext context) {
    final reduced = Motion.reduced(context);
    final fg = color ?? (contained ? context.colors.onSurfaceVariant : context.colors.primary);
    final spinnerSize = contained ? size * .48 : (size * .72).clamp(18.0, 32.0);
    final indicator = SizedBox.square(
      dimension: spinnerSize,
      child: CircularProgressIndicator(
        value: reduced ? 0.72 : null,
        strokeWidth: 2.5,
        strokeCap: StrokeCap.round,
        color: fg,
        backgroundColor: fg.withValues(alpha: .16),
      ),
    );
    return Semantics(
      label: 'Loading',
      child: contained
          ? ShapeBox(
              size: size,
              shape: Shapes.circle,
              color: context.colors.surfaceContainerHigh,
              child: indicator,
            )
          : SizedBox.square(
              dimension: size,
              child: Center(child: indicator),
            ),
    );
  }
}

/// Floating snackbar; [aboveDock] lifts it clear of the floating dock.
void showExpressiveSnack(
  BuildContext context,
  String message, {
  bool aboveDock = false,
  String? actionLabel,
  VoidCallback? onAction,
}) {
  final bottom = aboveDock ? kDockReserve + MediaQuery.paddingOf(context).bottom - 8 : 16.0;
  ScaffoldMessenger.of(context)
    ..hideCurrentSnackBar()
    ..showSnackBar(
      SnackBar(
        content: Text(message),
        margin: EdgeInsets.fromLTRB(16, 0, 16, bottom),
        duration: Duration(seconds: onAction == null ? 2 : 4),
        action: onAction == null ? null : SnackBarAction(label: actionLabel ?? 'Undo', onPressed: onAction),
      ),
    );
}
