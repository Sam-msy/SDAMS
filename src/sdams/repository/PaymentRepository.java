package sdams.repository;

import sdams.model.Payment;
import sdams.model.enums.PaymentStatus;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the Student module's repository for payment.txt, used only
 * by the placeholder BookingService to refund cancelled classes. Replace at
 * integration.
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class PaymentRepository extends FileRepository<Payment> {

    /** Column names written on the first line of payment.txt. */
    public static final String HEADER =
            "PaymentID|StudentID|ClassID|BookingID|Amount|BillingDate|PaymentDate|Status|PaymentMethod";

    public PaymentRepository() {
        super(Constants.PAYMENT_FILE, "PY", HEADER);
    }

    @Override
    protected Payment parseLine(String[] f) {
        DataFormat.requireFields(f, 9);
        return new Payment(f[0], f[1], f[2], f[3], DataFormat.parseMoney(f[4]), DateUtil.parseDate(f[5]),
                DateUtil.parseDate(f[6]), DataFormat.parseEnum(PaymentStatus.class, f[7]), DataFormat.nullable(f[8]));
    }
}
