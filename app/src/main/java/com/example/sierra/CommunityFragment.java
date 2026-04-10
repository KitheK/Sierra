package com.example.sierra;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.EventAdapter;
import com.example.sierra.adapter.FeedAdapter;
import com.example.sierra.adapter.GroupAdapter;
import com.example.sierra.adapter.LiveUserAdapter;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.entity.CommunityPostEntity;
import com.example.sierra.data.entity.GroupEntity;
import com.example.sierra.data.entity.ScrapbookEntryEntity;
import com.example.sierra.data.repository.CommunityPostRepository;
import com.example.sierra.data.repository.GroupRepository;
import com.example.sierra.data.repository.ScrapbookRepository;
import com.example.sierra.model.Event;
import com.example.sierra.model.FeedPost;
import com.example.sierra.model.Group;
import com.example.sierra.model.LiveUser;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

public class CommunityFragment extends Fragment {
    private GroupRepository groupRepository;
    private CommunityPostRepository postRepository;
    private ScrapbookRepository scrapbookRepository;
    private GroupAdapter groupAdapter;
    private EventAdapter eventAdapter;
    private FeedAdapter feedAdapter;
    private LiveUserAdapter liveUserAdapter;
    private final List<Group> allGroups = new ArrayList<>();
    private final List<Event> allEvents = new ArrayList<>();
    private final List<FeedPost> allPosts = new ArrayList<>();
    private String currentSearchQuery = "";
    private String currentSectionFilter = "All";
    private Uri selectedPostImageUri;
    private ActivityResultLauncher<Void> pickPostImageLauncher;
    private View cardFloatingSearch;
    private View cardFloatingFilter;
    private EditText floatingSearchInput;
    private LinearLayout chipAll;
    private LinearLayout chipGroups;
    private LinearLayout chipEvents;
    private LinearLayout chipPosts;
    private TextView chipAllText;
    private TextView chipGroupsText;
    private TextView chipEventsText;
    private TextView chipPostsText;
    private View groupsSection;
    private View groupsHeaderSection;
    private View eventsSection;
    private View feedSectionTitle;
    private View feedRecycler;

    public CommunityFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_community, container, false);
        groupRepository = new GroupRepository(requireActivity().getApplication());
        postRepository = new CommunityPostRepository(requireActivity().getApplication());
        scrapbookRepository = new ScrapbookRepository(requireActivity().getApplication());
        setupImagePicker();
        groupRepository.seedDefaultsIfEmpty();
        postRepository.seedDefaultsIfEmpty();

        setupGroups(view);
        setupLiveTrail(view);
        setupEvents(view);
        setupFeed(view);
        setupActions(view);
        setupFloatingControls(view);

        return view;
    }

    private void setupImagePicker() {
        pickPostImageLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {
                    if (bitmap == null) return;
                    Uri imageUri = saveBitmap(bitmap);
                    if (imageUri == null) {
                        Toast.makeText(getContext(), "Unable to save captured image", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    selectedPostImageUri = imageUri;
                    showCreatePostDetailsDialog(imageUri);
                });
    }

    private void setupActions(View root) {
        View createPost = root.findViewById(R.id.btn_add_photo_post);
        View search = root.findViewById(R.id.btn_search_community);
        View filter = root.findViewById(R.id.btn_filter_community);
        View seeAllGroups = root.findViewById(R.id.btn_see_all_groups);
        if (createPost != null) {
            createPost.setOnClickListener(v -> pickPostImageLauncher.launch(null));
        }
        if (search != null) {
            search.setOnClickListener(v -> {
                if (cardFloatingSearch.getVisibility() == View.VISIBLE) {
                    cardFloatingSearch.setVisibility(View.GONE);
                } else {
                    cardFloatingSearch.setVisibility(View.VISIBLE);
                    cardFloatingFilter.setVisibility(View.GONE);
                    floatingSearchInput.requestFocus();
                }
            });
        }
        if (filter != null) {
            filter.setOnClickListener(v -> {
                if (cardFloatingFilter.getVisibility() == View.VISIBLE) {
                    cardFloatingFilter.setVisibility(View.GONE);
                } else {
                    cardFloatingFilter.setVisibility(View.VISIBLE);
                    cardFloatingSearch.setVisibility(View.GONE);
                }
            });
        }
        if (seeAllGroups != null) {
            seeAllGroups.setOnClickListener(v ->
                    startActivity(new android.content.Intent(requireContext(), AllGroupsActivity.class)));
        }
    }

    private void setupFloatingControls(View root) {
        cardFloatingSearch = root.findViewById(R.id.card_floating_search_community);
        cardFloatingFilter = root.findViewById(R.id.card_floating_filter_community);
        floatingSearchInput = root.findViewById(R.id.et_floating_search_community);
        ImageButton closeSearch = root.findViewById(R.id.btn_close_search_community);

        chipAll = root.findViewById(R.id.chip_community_all);
        chipGroups = root.findViewById(R.id.chip_community_groups);
        chipEvents = root.findViewById(R.id.chip_community_events);
        chipPosts = root.findViewById(R.id.chip_community_posts);
        chipAllText = root.findViewById(R.id.tv_chip_community_all);
        chipGroupsText = root.findViewById(R.id.tv_chip_community_groups);
        chipEventsText = root.findViewById(R.id.tv_chip_community_events);
        chipPostsText = root.findViewById(R.id.tv_chip_community_posts);

        groupsHeaderSection = root.findViewById(R.id.section_groups_header);
        groupsSection = root.findViewById(R.id.rv_groups);
        eventsSection = root.findViewById(R.id.section_events);
        feedSectionTitle = root.findViewById(R.id.tv_feed_section_title);
        feedRecycler = root.findViewById(R.id.rv_feed);

        // Upcoming events live under Profile → My Routes; hide duplicate here.
        if (chipEvents != null) chipEvents.setVisibility(View.GONE);
        if (eventsSection != null) eventsSection.setVisibility(View.GONE);

        if (floatingSearchInput != null) {
            floatingSearchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentSearchQuery = s == null ? "" : s.toString().trim();
                    applyCommunitySearch(currentSearchQuery);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
        if (closeSearch != null) {
            closeSearch.setOnClickListener(v -> {
                currentSearchQuery = "";
                if (floatingSearchInput != null) {
                    floatingSearchInput.setText("");
                }
                cardFloatingSearch.setVisibility(View.GONE);
                applyCommunitySearch("");
            });
        }

        chipAll.setOnClickListener(v -> {
            currentSectionFilter = "All";
            applySectionFilter();
        });
        chipGroups.setOnClickListener(v -> {
            currentSectionFilter = "Groups";
            applySectionFilter();
        });
        chipEvents.setOnClickListener(v -> {
            currentSectionFilter = "Events";
            applySectionFilter();
        });
        chipPosts.setOnClickListener(v -> {
            currentSectionFilter = "Posts";
            applySectionFilter();
        });

        updateSectionChipStyles();
        applySectionFilter();
    }

    private void setupGroups(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_groups);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            groupAdapter = new GroupAdapter(new ArrayList<>());
            groupAdapter.setShowAddAction(true);
            groupAdapter.setOnAddClickListener(this::showCreateGroupDialog);
            rv.setAdapter(groupAdapter);
            groupRepository.getAll().observe(getViewLifecycleOwner(), groups -> {
                List<Group> uiItems = new ArrayList<>();
                if (groups != null) {
                    for (GroupEntity entity : groups) {
                        uiItems.add(new Group(entity.name, entity.memberCount, R.drawable.ic_people));
                    }
                }
                allGroups.clear();
                allGroups.addAll(uiItems);
                groupAdapter.submitList(uiItems);
            });
        }
    }

    private void setupLiveTrail(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_live_users);
        if (rv == null) return;
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        List<LiveUser> users = new ArrayList<>();
        users.add(new LiveUser("Kithe K.", "Poo Poo Pt", false));
        users.add(new LiveUser("Sarah C.", "Rattlesnake", false));
        users.add(new LiveUser("Marcus L.", "Mt Si Trail", true));
        users.add(new LiveUser("Jenny T.", "Lake Samm", true));
        liveUserAdapter = new LiveUserAdapter(users);
        rv.setAdapter(liveUserAdapter);
    }

    private void setupEvents(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_events);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(getContext()));
            List<Event> events = new ArrayList<>();
            events.add(new Event("Knox Mountain", "Kelowna, BC", "OCT", "12"));
            events.add(new Event("Pine Trail Lookout", "Kelowna, BC", "OCT", "15"));
            allEvents.clear();
            allEvents.addAll(events);
            eventAdapter = new EventAdapter(events);
            rv.setAdapter(eventAdapter);
        }
    }

    private void setupFeed(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_feed);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(getContext()));
            feedAdapter = new FeedAdapter(new ArrayList<>());
            feedAdapter.setOnPostActionListener(this::savePostToScrapbook);
            rv.setAdapter(feedAdapter);
            postRepository.getAll().observe(getViewLifecycleOwner(), posts -> {
                List<FeedPost> uiPosts = new ArrayList<>();
                if (posts != null) {
                    for (CommunityPostEntity entity : posts) {
                        String timeAgo = toTimeAgo(entity.createdAt);
                        uiPosts.add(new FeedPost(
                                entity.userName,
                                timeAgo,
                                entity.trailName,
                                entity.distance,
                                entity.elevation,
                                entity.duration,
                                entity.imageUri,
                                entity.likes,
                                entity.comments,
                                entity.shares
                        ));
                    }
                }
                allPosts.clear();
                allPosts.addAll(uiPosts);
                feedAdapter.submitList(uiPosts);
            });
        }
    }

    private void applyCommunitySearch(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        if (q.isEmpty()) {
            groupAdapter.submitList(new ArrayList<>(allGroups));
            eventAdapter.submitList(new ArrayList<>(allEvents));
            feedAdapter.submitList(new ArrayList<>(allPosts));
            applySectionFilter();
            return;
        }

        List<Group> filteredGroups = new ArrayList<>();
        for (Group group : allGroups) {
            if (group.name != null && group.name.toLowerCase(Locale.US).contains(q)) {
                filteredGroups.add(group);
            }
        }
        groupAdapter.submitList(filteredGroups);

        List<Event> filteredEvents = new ArrayList<>();
        for (Event event : allEvents) {
            String name = event.name == null ? "" : event.name.toLowerCase(Locale.US);
            String location = event.location == null ? "" : event.location.toLowerCase(Locale.US);
            if (name.contains(q) || location.contains(q)) {
                filteredEvents.add(event);
            }
        }
        eventAdapter.submitList(filteredEvents);

        List<FeedPost> filteredPosts = new ArrayList<>();
        for (FeedPost post : allPosts) {
            String user = post.userName == null ? "" : post.userName.toLowerCase(Locale.US);
            String trail = post.trailName == null ? "" : post.trailName.toLowerCase(Locale.US);
            if (user.contains(q) || trail.contains(q)) {
                filteredPosts.add(post);
            }
        }
        feedAdapter.submitList(filteredPosts);
        applySectionFilter();
    }

    private void applySectionFilter() {
        updateSectionChipStyles();
        boolean showGroups = "All".equals(currentSectionFilter) || "Groups".equals(currentSectionFilter);
        boolean showEvents = false;
        boolean showPosts = "All".equals(currentSectionFilter) || "Posts".equals(currentSectionFilter);

        if (groupsHeaderSection != null) groupsHeaderSection.setVisibility(showGroups ? View.VISIBLE : View.GONE);
        if (groupsSection != null) groupsSection.setVisibility(showGroups ? View.VISIBLE : View.GONE);
        if (eventsSection != null) eventsSection.setVisibility(showEvents ? View.VISIBLE : View.GONE);
        if (feedSectionTitle != null) feedSectionTitle.setVisibility(showPosts ? View.VISIBLE : View.GONE);
        if (feedRecycler != null) feedRecycler.setVisibility(showPosts ? View.VISIBLE : View.GONE);
    }

    private void updateSectionChipStyles() {
        applyChipState(chipAll, chipAllText, "All".equals(currentSectionFilter));
        applyChipState(chipGroups, chipGroupsText, "Groups".equals(currentSectionFilter));
        applyChipState(chipEvents, chipEventsText, "Events".equals(currentSectionFilter));
        applyChipState(chipPosts, chipPostsText, "Posts".equals(currentSectionFilter));
    }

    private void applyChipState(LinearLayout chip, TextView label, boolean selected) {
        if (chip == null || label == null) return;
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        label.setTextColor(ContextCompat.getColor(requireContext(), selected ? R.color.white : R.color.text_light));
    }

    private void showCreateGroupDialog() {
        if (!isAdded()) return;
        EditText input = new EditText(requireContext());
        input.setHint("Group name");
        input.setPadding(32, 24, 32, 24);
        new AlertDialog.Builder(requireContext())
                .setTitle("Create Group")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "Group name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    GroupEntity entity = new GroupEntity();
                    entity.name = name;
                    entity.description = "Created by community member";
                    entity.ownerUserId = AuthManager.getInstance(requireContext()).getCurrentUserId();
                    entity.memberCount = 1;
                    groupRepository.insert(entity);
                    Toast.makeText(getContext(), "Group created", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showCreatePostDetailsDialog(Uri imageUri) {
        if (!isAdded()) return;
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(36, 16, 36, 8);
        EditText trailInput = new EditText(requireContext());
        trailInput.setHint("Trail name");
        EditText distanceInput = new EditText(requireContext());
        distanceInput.setHint("Distance (e.g. 3.5 mi)");
        EditText elevationInput = new EditText(requireContext());
        elevationInput.setHint("Elevation (e.g. 275 m)");
        EditText durationInput = new EditText(requireContext());
        durationInput.setHint("Duration (e.g. 1h 20m)");

        container.addView(trailInput);
        container.addView(distanceInput);
        container.addView(elevationInput);
        container.addView(durationInput);

        new AlertDialog.Builder(requireContext())
                .setTitle("Route details")
                .setMessage("Photo captured. Add route details to publish.")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Post", (dialog, which) -> {
                    String trail = trailInput.getText().toString().trim();
                    if (trail.isEmpty()) trail = "Community Trail";
                    CommunityPostEntity entity = new CommunityPostEntity();
                    AuthManager authManager = AuthManager.getInstance(requireContext());
                    entity.userId = authManager.getCurrentUserId();
                    entity.userName = authManager.getCurrentUserName();
                    entity.trailName = trail;
                    entity.distance = valueOrFallback(distanceInput.getText().toString(), "0.0 mi");
                    entity.elevation = valueOrFallback(elevationInput.getText().toString(), "0 m");
                    entity.duration = valueOrFallback(durationInput.getText().toString(), "0m");
                    entity.imageUri = imageUri.toString();
                    entity.likes = 0;
                    entity.comments = 0;
                    entity.shares = 0;
                    postRepository.insert(entity);
                    selectedPostImageUri = null;
                    Toast.makeText(getContext(), "Post added to Activity feed", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private Uri saveBitmap(Bitmap bitmap) {
        if (!isAdded()) return null;
        File dir = new File(requireContext().getFilesDir(), "community_photos");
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

    private void savePostToScrapbook(FeedPost post) {
        AuthManager authManager = AuthManager.getInstance(requireContext());
        ScrapbookEntryEntity entry = new ScrapbookEntryEntity();
        entry.userId = authManager.getCurrentUserId();
        entry.title = "Trail memory: " + post.trailName;
        entry.note = post.userName + " • " + post.timeAgo;
        entry.imageUri = post.imageUri;
        scrapbookRepository.insert(entry);
        Toast.makeText(getContext(), "Saved to scrapbook", Toast.LENGTH_SHORT).show();
    }

    private String valueOrFallback(String value, String fallback) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private String toTimeAgo(long timestamp) {
        long diffMinutes = Math.max(1, (System.currentTimeMillis() - timestamp) / 60000L);
        if (diffMinutes < 60) {
            return diffMinutes + "m ago";
        }
        long hours = diffMinutes / 60;
        if (hours < 24) {
            return hours + "h ago";
        }
        return new java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(new Date(timestamp));
    }
}