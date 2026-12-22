package com.example.daftarii.customers;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.daftarii.R;
import com.example.daftarii.data.CustomerRepository;
import com.example.daftarii.logic.Money;
import com.example.daftarii.logic.Validators;
import com.example.daftarii.util.Event;

import java.util.Calendar;

/**
 * منطق نافذة "زبون جديد". مربوط بالرئيسية (مش بالنافذة)، لأنه النافذة بتسكّر
 * قبل ما يرد السيرفر، ولازم نقدر نعرض رسالة إذا الحفظ فشل.
 */
public class NewCustomerViewModel extends AndroidViewModel {

    public static final int DEFAULT_DUE_DAYS = 7;

    private final CustomerRepository repo = new CustomerRepository();

    private final MutableLiveData<Integer> nameError = new MutableLiveData<>();
    private final MutableLiveData<Integer> phoneError = new MutableLiveData<>();
    private final MutableLiveData<Integer> amountError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saving = new MutableLiveData<>(false);
    private final MutableLiveData<Long> dueDate = new MutableLiveData<>(0L);
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();

    /** بيتغيّر كل ما النافذة تفتح أو تتسكّر، فأي رد قديم بينتسى. */
    private int session = 0;

    public NewCustomerViewModel(@NonNull Application app) {
        super(app);
    }

    public LiveData<Integer> getNameError() { return nameError; }
    public LiveData<Integer> getPhoneError() { return phoneError; }
    public LiveData<Integer> getAmountError() { return amountError; }
    public LiveData<Boolean> getSaving() { return saving; }
    /** موعد السداد، أو 0 إذا بدون موعد. */
    public LiveData<Long> getDueDate() { return dueDate; }
    /** النافذة بتسكّر لما توصل. */
    public LiveData<Event<Boolean>> getSaved() { return saved; }
    /** رسائل للرئيسية: انحفظ، أو فشل الحفظ. */
    public LiveData<Event<Integer>> getMessage() { return message; }

    /** لما النافذة تفتح من جديد: بنمسح أخطاء المرة اللي قبل. */
    public void open() {
        session++;
        nameError.setValue(null);
        phoneError.setValue(null);
        amountError.setValue(null);
        saving.setValue(false);
        setDueInDays(DEFAULT_DUE_DAYS);
    }

    /** إلغاء: لو كنا بنفحص الرقم، ما بنكمّل حفظ. */
    public void cancel() {
        session++;
        saving.setValue(false);
    }

    public void setDueInDays(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, days);
        setDueDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
    }

    /** الساعة 12 الظهر، عشان اليوم ما يتغيّر مع التوقيت الصيفي. */
    public void setDueDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, day, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        dueDate.setValue(cal.getTimeInMillis());
    }

    public void clearDueDate() {
        dueDate.setValue(0L);
    }

    public void save(String name, String phone, String amount) {
        if (Boolean.TRUE.equals(saving.getValue())) return;

        Integer nErr = CustomerMessages.nameError(Validators.customerName(name));
        Integer pErr = CustomerMessages.phoneError(Validators.phone(phone));
        Integer aErr = CustomerMessages.firstDebtError(Validators.amount(amount));
        nameError.setValue(nErr);
        phoneError.setValue(pErr);
        amountError.setValue(aErr);
        if (nErr != null || pErr != null || aErr != null) return;

        Long parsed = Money.parseToAgorot(amount);
        long firstDebt = parsed == null ? 0L : parsed;
        Long due = dueDate.getValue();
        long dueMillis = due == null ? 0L : due;

        saving.setValue(true);
        int current = session;
        repo.phoneExists(phone, exists -> {
            if (current != session) return;
            saving.setValue(false);
            if (exists) {
                phoneError.setValue(R.string.customer_phone_exists);
                return;
            }
            // ما بنستنى السيرفر: بدون نت الحفظ بيصير محلياً، والزبون بيطلع بالقائمة على طول
            repo.add(name, phone, dueMillis, firstDebt,
                    getApplication().getString(R.string.customer_first_debt_note), ok -> {
                        if (!ok) message.setValue(new Event<>(R.string.customer_save_failed));
                    });
            message.setValue(new Event<>(R.string.customer_saved));
            saved.setValue(new Event<>(true));
        });
    }
}
