package ru.reshetnikov.bookdepository;


import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.fragment.app.DialogFragment;

public class ZoomDialogFragment extends DialogFragment {

    private static final String ARG_PHOTO_PATH = "photo_path";

    public static ZoomDialogFragment newInstance(String photoPath) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, photoPath);
        ZoomDialogFragment fragment = new ZoomDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.dialog_zoom, container, false);

        String photoPath = getArguments().getString(ARG_PHOTO_PATH);
        ImageView imageView = v.findViewById(R.id.zoom_image);

        if (photoPath != null) {
            Bitmap bitmap = PictureUtils.getScaledBitmap(photoPath, getActivity());
            imageView.setImageBitmap(bitmap);
        }

        // Закрыть диалог при нажатии на картинку
        imageView.setOnClickListener(v1 -> dismiss());

        return v;
    }
}