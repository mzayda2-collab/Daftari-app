package com.example.daftarii;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.example.daftarii.customers.CustomerDetailViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** نافذة تعديل اسم الزبون ورقمه. كل المنطق بـ CustomerDetailViewModel. */
public class EditCustomerBottomSheet extends BottomSheetDialogFragment {

    public static final String TAG = "EditCustomerBottomSheet";

    private CustomerDetailViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_edit_customer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CustomerDetailViewModel.class);

        TextInputEditText etName = view.findViewById(R.id.etEditName);
        TextInputEditText etPhone = view.findViewById(R.id.etEditPhone);
        View btnSave = view.findViewById(R.id.btnSaveEdit);

        // أول مرة بس، مش لما الشاشة تلف، عشان ما نمسح اللي كتبه
        if (savedInstanceState == null) {
            viewModel.openEdit();
            Customer c = viewModel.getCustomer().getValue();
            if (c != null) {
                etName.setText(c.getName());
                etPhone.setText(c.getPhone());
            }
        }

        view.findViewById(R.id.btnCancelEdit).setOnClickListener(v -> {
            viewModel.cancelEdit();
            dismiss();
        });
        btnSave.setOnClickListener(v -> viewModel.saveDetails(text(etName), text(etPhone)));

        showError(view.findViewById(R.id.tilEditName), viewModel.getNameError());
        showError(view.findViewById(R.id.tilEditPhone), viewModel.getPhoneError());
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
        if (viewModel != null) viewModel.cancelEdit();
    }

    private void showError(TextInputLayout field, LiveData<Integer> error) {
        error.observe(getViewLifecycleOwner(), res ->
                field.setError(res == null ? null : getString(res)));
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
