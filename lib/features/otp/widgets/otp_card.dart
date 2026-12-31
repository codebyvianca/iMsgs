import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'package:msgs/services/sms/categorization/otp_parser.dart';
import 'package:msgs/ui/ui.dart';

/// A one-time code card: calm tonal Apple surface with a circular key badge and tabular digits.
class OtpCard extends StatelessWidget {
  final OtpData otpData;

  const OtpCard({super.key, required this.otpData});

  @override
  Widget build(BuildContext context) {
    final c = context.colors;
    return Padding(
      padding: const EdgeInsets.only(right: 10),
      child: LuminousElastic.tile(
        semanticLabel: 'Copy code ${otpData.code} from ${otpData.serviceName}',
        onTap: () {
          HapticFeedback.lightImpact();
          Clipboard.setData(ClipboardData(text: otpData.code));
          showExpressiveSnack(context, 'Copied ${otpData.code}', aboveDock: true);
        },
        child: Container(
          width: 176,
          padding: const EdgeInsets.fromLTRB(14, 12, 14, 12),
          decoration: ShapeDecoration(
            shape: Shapes.tile.copyWith(side: BorderSide(color: c.outlineVariant.withValues(alpha: .5), width: 0.5)),
            color: context.groupContainer,
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  ShapeBox(
                    size: 26,
                    shape: Shapes.circle,
                    color: c.primaryContainer,
                    child: Icon(Icons.key_rounded, size: 14, color: c.onPrimaryContainer),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      otpData.serviceName,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: context.type.labelLargeEmphasized.copyWith(color: c.onSurface),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 8),
              FittedBox(
                fit: BoxFit.scaleDown,
                alignment: Alignment.centerLeft,
                child: Text(
                  otpData.code,
                  style: context.type.headlineMediumEmphasized.copyWith(
                    color: c.primary,
                    letterSpacing: 1.5,
                    fontFeatures: kTabularNums,
                  ),
                ),
              ),
              const SizedBox(height: 2),
              Row(
                children: [
                  Icon(
                    otpData.validity != null ? Icons.timer_outlined : Icons.content_copy_rounded,
                    size: 13,
                    color: c.onSurfaceVariant,
                  ),
                  const SizedBox(width: 4),
                  Expanded(
                    child: Text(
                      otpData.validity != null ? _remaining(otpData.validity!) : 'Tap to copy',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: context.text.labelMedium?.copyWith(
                        color: c.onSurfaceVariant,
                        fontFeatures: kTabularNums,
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  static String _remaining(Duration d) => d.inMinutes < 1 ? 'Expires soon' : '${d.inMinutes} min left';
}
