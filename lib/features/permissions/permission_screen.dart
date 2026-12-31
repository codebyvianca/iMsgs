import 'package:material_ui/material_ui.dart';
import 'package:permission_handler/permission_handler.dart';
import 'package:msgs/features/inbox/inbox_screen.dart';

import 'package:msgs/ui/ui.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:msgs/services/sms/repository/sms_repository.dart';

class PermissionScreen extends StatefulWidget {
  const PermissionScreen({super.key});

  @override
  State<PermissionScreen> createState() => _PermissionScreenState();
}

class _PermissionScreenState extends State<PermissionScreen> with WidgetsBindingObserver {
  bool _isLoading = false;
  bool _permsDenied = false;

  /// initState and every resume both check permissions; without this guard two checks that
  /// complete together push the inbox twice.
  bool _navigated = false;

  // ── Lifecycle ──────────────────────────────────────────────────────────────

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _checkAndAdvance();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  /// Re-check when user comes back from settings / default SMS dialog.
  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed && !_isLoading) {
      _checkAndAdvance();
    }
  }

  // ── Core Logic ─────────────────────────────────────────────────────────────

  /// Minimum requirement: SMS + Contacts. Notifications and Default SMS are
  /// optional — we prompt but do not block.
  Future<void> _checkAndAdvance() async {
    final smsGranted = await Permission.sms.isGranted;
    final contactsGranted = await Permission.contacts.isGranted;

    if (!mounted) return;

    if (smsGranted && contactsGranted) {
      _navigateToInbox();
    }
  }

  Future<void> _requestPermissions() async {
    setState(() {
      _isLoading = true;
      _permsDenied = false;
    });

    // Step 1 — Request SMS + Contacts (the only hard requirements)
    final statuses = await [
      Permission.sms,
      Permission.contacts,
      Permission.notification, // soft — don't block if denied
    ].request();

    if (!mounted) return;

    final smsGranted = statuses[Permission.sms]?.isGranted ?? false;
    final contactsGranted = statuses[Permission.contacts]?.isGranted ?? false;

    if (smsGranted && contactsGranted) {
      // Step 2 — Soft-prompt for Default SMS App (fire-and-forget).
      // We navigate immediately; the dialog appears on top.
      // If user accepts, background SMS receiving will work.
      // If user denies, the app still works for reading and sending.
      final repo = context.read<SmsRepository>();
      _navigateToInbox();

      final isDefault = await repo.isDefaultSmsApp();
      if (!isDefault) {
        repo.requestDefaultSmsApp(); // fire and forget
      }
    } else {
      setState(() {
        _isLoading = false;
        _permsDenied = true;
      });
    }
  }

  void _navigateToInbox() {
    if (!mounted || _navigated) return;
    _navigated = true;
    Navigator.pushReplacement(context, inboxRoute());
  }

  Future<void> _openSettings() async {
    await openAppSettings();
  }

  // ── UI ─────────────────────────────────────────────────────────────────────

  @override
  Widget build(BuildContext context) {
    final c = context.colors;
    final insets = MediaQuery.paddingOf(context);
    final denied = _permsDenied;

    return Material(
      color: c.surface,
      child: Padding(
        padding: EdgeInsets.fromLTRB(24, insets.top + 24, 24, insets.bottom + 24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const Spacer(),
            Center(child: _Hero(denied: denied)),
            const SizedBox(height: 36),
            _OnboardingSwitcher(
              child: Column(
                key: ValueKey(denied),
                children: [
                  Text(
                    denied ? 'Permission needed' : 'Welcome to Messages',
                    textAlign: TextAlign.center,
                    style: context.type.displaySmallEmphasized.copyWith(color: c.onSurface),
                  ),
                  const SizedBox(height: 12),
                  Text(
                    denied
                        ? 'Messages needs access to SMS and Contacts to work. Please grant both.'
                        : 'Fast, private texting with smart codes and payments, entirely on-device.',
                    textAlign: TextAlign.center,
                    style: context.text.bodyLarge?.copyWith(color: c.onSurfaceVariant),
                  ),
                  if (denied) ...[
                    const SizedBox(height: 20),
                    Container(
                      padding: const EdgeInsets.all(16),
                      decoration: ShapeDecoration(shape: Shapes.sheetGroup, color: context.groupContainer),
                      child: Row(
                        children: [
                          const SettingIcon(Icons.info_outline_rounded),
                          const SizedBox(width: 14),
                          Expanded(
                            child: Text(
                              'On MIUI / HyperOS / Funtouch OS you may need to approve SMS access '
                              'manually in Settings → App permissions.',
                              style: context.text.bodyMedium?.copyWith(color: c.onSurfaceVariant),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ],
              ),
            ),
            const Spacer(),
            BigActionButton(
              text: denied ? 'Open app settings' : 'Get started',
              icon: denied ? Icons.settings_rounded : Icons.arrow_forward_rounded,
              loading: _isLoading,
              onTap: denied ? _openSettings : _requestPermissions,
            ),
            AnimatedSize(
              duration: const Duration(milliseconds: 260),
              curve: Curves.easeOutCubic,
              child: denied
                  ? Padding(
                      padding: const EdgeInsets.only(top: 12),
                      child: BigActionButton(
                        text: 'Try again',
                        container: c.primaryContainer,
                        content: c.onPrimaryContainer,
                        onTap: _isLoading ? null : _requestPermissions,
                      ),
                    )
                  : const SizedBox(width: double.infinity),
            ),
          ],
        ),
      ),
    );
  }
}

/// Onboarding swap: spring slide + 220ms fade.
class _OnboardingSwitcher extends StatelessWidget {
  const _OnboardingSwitcher({required this.child});
  final Widget child;

  static final _curve = SpringCurve(Motion.onboarding);

  @override
  Widget build(BuildContext context) {
    if (Motion.reduced(context)) {
      return AnimatedSwitcher(
        duration: const Duration(milliseconds: 120),
        layoutBuilder: (current, previous) => Stack(alignment: Alignment.topCenter, children: [...previous, ?current]),
        child: child,
      );
    }
    return AnimatedSwitcher(
      duration: _curve.settleDuration,
      // Keep the shared animation normalized to [0, 1] so Interval never asserts on spring overshoot.
      switchInCurve: Curves.linear,
      switchOutCurve: Curves.easeIn,
      layoutBuilder: (current, previous) => Stack(alignment: Alignment.topCenter, children: [...previous, ?current]),
      transitionBuilder: (child, anim) {
        final incoming = child.key == this.child.key;
        final slideAnim = incoming ? CurvedAnimation(parent: anim, curve: _curve) : anim;
        return FadeTransition(
          opacity: CurvedAnimation(parent: anim, curve: const Interval(0, .35)),
          child: SlideTransition(
            position: Tween(begin: Offset(incoming ? .25 : -.25, 0), end: Offset.zero).animate(slideAnim),
            child: child,
          ),
        );
      },
      child: child,
    );
  }
}

/// Calm layered circular hero badge replacing the rotating Material 3 cookie stack.
class _Hero extends StatelessWidget {
  const _Hero({required this.denied});
  final bool denied;

  @override
  Widget build(BuildContext context) {
    final c = context.colors;
    final bg = denied ? c.errorContainer : c.primaryContainer;
    final fg = denied ? c.error : c.primary;
    final onFg = denied ? c.onError : c.onPrimary;
    return SizedBox.square(
      dimension: 156,
      child: Stack(
        alignment: Alignment.center,
        children: [
          AnimatedContainer(
            duration: Motion.colour,
            width: 156,
            height: 156,
            decoration: ShapeDecoration(
              shape: CircleBorder(side: BorderSide(color: c.outlineVariant.withValues(alpha: .35), width: 1)),
              color: bg.withValues(alpha: .65),
            ),
          ),
          AnimatedContainer(
            duration: Motion.colour,
            width: 96,
            height: 96,
            decoration: ShapeDecoration(shape: Shapes.circle, color: fg),
            child: AnimatedSwitcher(
              duration: const Duration(milliseconds: 200),
              child: Icon(
                denied ? Icons.lock_rounded : Icons.chat_bubble_rounded,
                key: ValueKey(denied),
                size: 40,
                color: onFg,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
