package com.example.sierra;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.entity.CommunityPostEntity;
import com.example.sierra.data.repository.CommunityPostRepository;
import com.example.sierra.util.DistanceFormat;
import com.example.sierra.util.ElevationFormat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class AddActivityPhotoActivity extends AppCompatActivity {

    private static final String EXTRA_ROUTE_NAME = "extra_route_name";
    private static final String EXTRA_DISTANCE_M = "extra_distance_m";
    private static final String EXTRA_ELEVATION_M = "extra_elevation_m";
    private static final String EXTRA_EST_MIN = "extra_est_min";

    public static android.content.Intent newIntent(
            android.content.Context context,
            String routeName,
            double distanceMeters,
            double elevationMeters,
            int estMinutes
    ) {
        return new android.content.Intent(context, AddActivityPhotoActivity.class)
                .putExtra(EXTRA_ROUTE_NAME, routeName)
                .putExtra(EXTRA_DISTANCE_M, distanceMeters)
                .putExtra(EXTRA_ELEVATION_M, elevationMeters)
                .putExtra(EXTRA_EST_MIN, estMinutes);
    }

    private CommunityPostRepository postRepository;
    private ImageView ivPreview;
    private EditText etCaption;
    private Uri imageUri;

    private final ActivityResultLauncher<Void> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            bitmap -> {
                if (bitmap == null) return;
                imageUri = saveBitmap(bitmap);
                ivPreview.setImageBitmap(bitmap);
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_activity_photo);

        postRepository = new CommunityPostRepository(getApplication());
        ivPreview = findViewById(R.id.iv_preview);
        etCaption = findViewById(R.id.et_caption);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_take_photo).setOnClickListener(v -> cameraLauncher.launch(null));
        findViewById(R.id.btn_post_activity).setOnClickListener(v -> postToActivity());
    }

    private void postToActivity() {
        if (imageUri == null) {
            Toast.makeText(this, "Take a photo first", Toast.LENGTH_SHORT).show();
            return;
        }
        String routeName = getIntent().getStringExtra(EXTRA_ROUTE_NAME);
        double distanceM = getIntent().getDoubleExtra(EXTRA_DISTANCE_M, 0.0);
        double elevationM = getIntent().getDoubleExtra(EXTRA_ELEVATION_M, 0.0);
        int estMin = getIntent().getIntExtra(EXTRA_EST_MIN, 0);

        CommunityPostEntity post = new CommunityPostEntity();
        AuthManager auth = AuthManager.getInstance(this);
        post.userId = auth.getCurrentUserId();
        post.userName = auth.getCurrentUserName();
        post.trailName = routeName != null && !routeName.isEmpty() ? routeName : "Saved Route";
        String caption = etCaption.getText().toString().trim();
        post.distance = DistanceFormat.formatKm(distanceM);
        post.elevation = ElevationFormat.formatStatMeters(elevationM);
        post.duration = estMin > 0 ? (estMin < 60 ? estMin + "m" : (estMin / 60) + "h " + (estMin % 60) + "m") : "—";
        post.imageUri = imageUri.toString();
        post.likes = 0;
        post.comments = 0;
        post.shares = 0;
        if (!caption.isEmpty()) {
            post.trailName = post.trailName + " - " + caption;
        }
        postRepository.insert(post);
        Toast.makeText(this, "Posted to Activity", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Nullable
    private Uri saveBitmap(Bitmap bitmap) {
        File dir = new File(getFilesDir(), "community_photos");
        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }
        File file = new File(dir, "post_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            return Uri.fromFile(file);
        } catch (IOException e) {
            return null;
        }
    }
}
