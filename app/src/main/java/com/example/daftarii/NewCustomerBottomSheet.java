package com.example.daftarii;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.daftarii.customers.NewCustomerViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/** نافذة "زبون جديد" (القصة #8). كل المنطق بـ NewCustomerViewModel. */
public class NewCustomerBottomSheet extends BottomSheetDialogFragment {

    public static final String TAG = "NewCustomerBottomSheet";

    private NewCustomerViewModel viewModel;
    private ChipGroup chips;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_new_customer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(NewCustomerViewModel.class);
        // أول مرة بس، مش لما الشاشة تلف
        if (savedInstanceState == null) viewModel.open();

        TextInputEditText etName = view.findViewById(R.id.etCustomerName);
        TextInputEditText etPhone = view.findViewById(R.id.etCustomerPhone);
        TextInputEditText etAmount = view.findViewById(R.id.etFirstDebt);
        View btnSave = view.findViewById(R.id.btnSaveCustomer);

        view.findViewById(R.id.btnCancelCustomer).setOnClickListener(v -> {
            viewModel.cancel();
            dismiss();
        });
        btnSave.setOnClickListener(v -> viewModel.save(text(etName), text(etPhone), text(etAmount)));

        setupDueDate(view);

        showError(view.findViewById(R.id.tilCustomerName), viewModel.getNameError());
        showError(view.findViewById(R.id.tilCustomerPhone), viewModel.getPhoneError());
        showError(view.findViewById(R.id.tilFirstDebt), viewModel.getAmountError());
        viewModel.getSaving().observe(getViewLifecycleOwner(), saving ->
                btnSave.setEnabled(!Boolean.TRUE.equals(saving)));
        viewModel.getSaved().observe(getViewLifecycleOwner(), event -> {
            if (event.getIfNotHandled() != null) dismiss();
        });
    }

    /** لما المستخدم يسكّر النافذة بزر الرجوع أو بالسحب. */
    @Override
    public void onCancel(@NonNull DialogInterface dialog) {
        super.onCancel(dialog);
        if (viewModel != null) viewModel.cancel();
    }

    private void setupDueDate(View view) {
        chips = view.findViewById(R.id.chipGroupDue);
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if (id == R.id.chipDueNone) viewModel.clearDueDate();
            else if (id == R.id.chipDueWeek) viewModel.setDueInDays(7);
            else if (id == R.id.chipDueTwoWeeks) viewModel.setDueInDays(14);
            else if (id == R.id.chipDueMonth) viewModel.setDueInDays(30);
        });
        // click مش checked: عشان الكبسة التانية على "تاريخ محدد" ترجع تفتح التقويم
        view.findViewById(R.id.chipDueCustom).setOnClickListener(v -> pickDate());

        TextView hint = view.findViewById(R.id.tvDueHint);
        viewModel.getDueDate().observe(getViewLifecycleOwner(), millis -> {
            if (millis == null || millis == 0L) {
                hint.setText(R.string.customer_due_none);
            } else {
                hint.setText(getString(R.string.customer_due_hint,
                        DateFormat.getDateInstance(DateFormat.LONG).format(new Date(millis))));
            }
        });
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();
        Long current = viewModel.getDueDate().getValue();
        if (current != null && current > 0) cal.setTimeInMillis(current);
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (picker, year, month, day) -> viewModel.setDueDate(year, month, day),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        // سكّر التقويم بدون ما يختار: بنرجع للأسبوع
        dialog.setOnCancelListener(d -> chips.check(R.id.chipDueWeek));
        dialog.show();
    }

    private void showError(TextInputLayout field, androidx.lifecycle.LiveData<Integer> error) {
        error.observe(getViewLifecycleOwner(), res ->
                field.setError(res == null ? null : getString(res)));
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
