package com.example.daftarii.customers;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.daftarii.Customer;
import com.example.daftarii.R;
import com.example.daftarii.data.CustomerRepository;
import com.example.daftarii.logic.DueDates;
import com.example.daftarii.logic.Validators;
import com.example.daftarii.util.Event;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.TimeZone;

/** حساب زبون واحد: عرض بياناته، وتعديل الاسم والرقم وموعد السداد (القصة #10). */
public class CustomerDetailViewModel extends ViewModel {

    private final CustomerRepository repo = new CustomerRepository();

    private final MutableLiveData<Customer> customer = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> notFound = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();

    private final MutableLiveData<Integer> nameError = new MutableLiveData<>();
    private final MutableLiveData<Integer> phoneError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saving = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();

    private ListenerRegistration registration;
    /** بيتغيّر كل ما نافذة التعديل تفتح أو تتسكّر، فأي رد قديم بينتسى. */
    private int session = 0;

    public LiveData<Customer> getCustomer() { return customer; }
    /** الزبون مش موجود: الشاشة بتتسكّر. */
    public LiveData<Event<Boolean>> getNotFound() { return notFound; }
    public LiveData<Event<Integer>> getMessage() { return message; }
    public LiveData<Integer> getNameError() { return nameError; }
    public LiveData<Integer> getPhoneError() { return phoneError; }
    public LiveData<Boolean> getSaving() { return saving; }
    /** نافذة التعديل بتتسكّر لما توصل. */
    public LiveData<Event<Boolean>> getSaved() { return saved; }

    public void start(String customerId) {
        stop();
        registration = repo.listenOne(customerId, c -> {
            if (c == null) notFound.setValue(new Event<>(true));
            else customer.setValue(c);
        }, error -> message.setValue(new Event<>(R.string.load_failed)));
    }

    public void stop() {
        if (registration != null) registration.remove();
        registration = null;
    }

    @Override
    protected void onCleared() {
        stop();
    }

    // ---------------- موعد السداد ----------------

    public void setDueDate(int year, int month, int day) {
        saveDueDate(DueDates.atNoon(year, month, day, TimeZone.getDefault()));
    }

    public void clearDueDate() {
        saveDueDate(0);
    }

    private void saveDueDate(long dueDate) {
        Customer c = customer.getValue();
        if (c == null) return;
        // الـ listener بيوصّل الموعد الجديد، والحالة بتنحسب منه من جديد
        repo.updateDueDate(c.getId(), dueDate, this::onServerAnswer);
    }

    // ---------------- الاسم والرقم ----------------

    /** لما نافذة التعديل تفتح من جديد. */
    public void openEdit() {
        session++;
        nameError.setValue(null);
        phoneError.setValue(null);
        saving.setValue(false);
    }

    /** إلغاء: لو كنا بنفحص الرقم، ما بنكمّل حفظ. */
    public void cancelEdit() {
        session++;
        saving.setValue(false);
    }

    public void saveDetails(String name, String phone) {
        Customer c = customer.getValue();
        if (c == null || Boolean.TRUE.equals(saving.getValue())) return;

        Integer nErr = CustomerMessages.nameError(Validators.customerName(name));
        Integer pErr = CustomerMessages.phoneError(Validators.phone(phone));
        nameError.setValue(nErr);
        phoneError.setValue(pErr);
        if (nErr != null || pErr != null) return;

        saving.setValue(true);
        int current = session;
        repo.phoneExists(phone, c.getId(), exists -> {
            if (current != session) return;
            saving.setValue(false);
            if (exists) {
                phoneError.setValue(R.string.customer_phone_exists);
                return;
            }
            // ما بنستنى السيرفر: بدون نت الحفظ بيصير محلياً
            repo.updateDetails(c.getId(), name, phone, this::onServerAnswer);
            message.setValue(new Event<>(R.string.customer_updated));
            saved.setValue(new Event<>(true));
        });
    }

    private void onServerAnswer(boolean ok) {
        if (!ok) message.setValue(new Event<>(R.string.customer_save_failed));
    }
}
