import 'package:material_ui/material_ui.dart';
import 'package:msgs/ui/ui.dart';

class TransactionData {
  final String amount;
  final bool isCredit;
  final String accountOrEntity;

  TransactionData({required this.amount, required this.isCredit, required this.accountOrEntity});

  static final _amount = RegExp(r'(?:\b(?:rs\.?|inr)|₹)\s?([\d,]+(?:\.\d{1,2})?)', caseSensitive: false);
  static final _account = RegExp(
    r'(?:a/c|acct|account|card)(?:\s*no\.?)?[\s:]*(?:ending(?:\s+with)?\s*|[x*]+\s*)?(\d{3,6})\b',
    caseSensitive: false,
  );
  static final _credit = RegExp(r'\b(credited|received|deposited|refund(ed)?)\b', caseSensitive: false);
  static final _debit = RegExp(r'\b(debited|spent|paid|withdrawn|sent|purchase)\b', caseSensitive: false);

  static TransactionData? extract(String messageText) {
    final amtMatch = _amount.firstMatch(messageText);
    if (amtMatch == null) return null;
    final amount = amtMatch.group(1)!;

    // "Rs 500 debited from A/c X and credited to beneficiary" is a debit for the reader. Decide
    // by whichever verb comes first rather than by whether "credited" appears anywhere.
    final credit = _credit.firstMatch(messageText)?.start;
    final debit = _debit.firstMatch(messageText)?.start;
    final isCredit = credit != null && (debit == null || credit < debit);

    final acct = _account.firstMatch(messageText);
    final entity = acct != null ? 'A/C …${acct.group(1)}' : 'Account';

    return TransactionData(amount: amount, isCredit: isCredit, accountOrEntity: entity);
  }
}

/// A bank transaction as a calm Apple hairline list row: circular muted badge, label, account,
/// and tabular trailing amount.
class TransactionCard extends StatelessWidget {
  final TransactionData data;

  const TransactionCard({super.key, required this.data});

  @override
  Widget build(BuildContext context) {
    final c = context.colors;
    final badgeBg = data.isCredit ? c.tertiaryContainer : c.errorContainer;
    final badgeFg = data.isCredit ? c.onTertiaryContainer : c.onErrorContainer;
    final amountColor = data.isCredit ? c.tertiary : c.onSurface;
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
          child: Row(
            children: [
              ShapeBox(
                size: 40,
                shape: Shapes.circle,
                color: badgeBg,
                child: Icon(
                  data.isCredit ? Icons.south_west_rounded : Icons.north_east_rounded,
                  size: 20,
                  color: badgeFg,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      data.isCredit ? 'Received' : 'Spent',
                      style: context.type.titleMediumEmphasized.copyWith(color: c.onSurface),
                    ),
                    Text(
                      data.accountOrEntity,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: context.text.bodyMedium?.copyWith(color: c.onSurfaceVariant),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              Text(
                '${data.isCredit ? '+' : '−'}₹${data.amount}',
                style: context.type.titleLargeEmphasized.copyWith(color: amountColor, fontFeatures: kTabularNums),
              ),
            ],
          ),
        ),
        Container(
          margin: const EdgeInsets.only(left: 68),
          height: 0.5,
          color: c.outlineVariant.withValues(alpha: .6),
        ),
      ],
    );
  }
}
