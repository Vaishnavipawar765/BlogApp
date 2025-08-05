package com.example.blogapp;





// BlogAdapter.java (Updated)


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class BlogAdapter extends RecyclerView.Adapter<BlogAdapter.BlogViewHolder> implements Filterable {

    private List<Blog> blogList;
    private List<Blog> originalList;
    private Context context;
    private OnBlogActionListener listener;

    public interface OnBlogActionListener {
        default void onItemClick(Blog blog) {}
        default void onEditClick(Blog blog) {}
        default void onDeleteClick(Blog blog) {}
    }

    public BlogAdapter(List<Blog> blogList, Context context, OnBlogActionListener listener) {
        this.blogList = new ArrayList<>(blogList);
        this.originalList = new ArrayList<>(blogList);
        this.context = context;
        this.listener = listener;
    }
    // ✅ Add this missing method
    public void updateOriginalList(List<Blog> newList) {
        this.originalList = new ArrayList<>(newList);
        this.blogList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BlogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blog, parent, false);
        return new BlogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BlogViewHolder holder, int position) {
        Blog blog = blogList.get(position);
        if (blog == null) return;

        holder.title.setText(blog.getTitle());
        holder.date.setText(blog.getDate());

        String authorText = "By " + blog.getAuthor();
        if (blog.getRole() != null && !blog.getRole().isEmpty()) {
            authorText += " (" + blog.getRole() + ")";
        }
        holder.author.setText(authorText);

        String snippet = blog.getContent() != null && blog.getContent().length() > 100
                ? blog.getContent().substring(0, 100) + "..."
                : blog.getContent();
        holder.contentSnippet.setText(snippet);

        // ✅ Load image from URL
        Glide.with(context)
                .load(blog.getImageUrl())
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(holder.thumbnail);

        // Clicks
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(blog);
        });

        // Role-based buttons
        if (UserSession.isAdmin() || UserSession.isCaptain()) {
            holder.editIcon.setVisibility(View.VISIBLE);
            holder.deleteIcon.setVisibility(View.VISIBLE);

            holder.editIcon.setOnClickListener(v -> listener.onEditClick(blog));
            holder.deleteIcon.setOnClickListener(v -> listener.onDeleteClick(blog));
        } else {
            holder.editIcon.setVisibility(View.GONE);
            holder.deleteIcon.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return blogList.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<Blog> filtered = new ArrayList<>();
                if (constraint == null || constraint.length() == 0) {
                    filtered.addAll(originalList);
                } else {
                    String query = constraint.toString().toLowerCase().trim();
                    for (Blog blog : originalList) {
                        if (blog.getTitle().toLowerCase().contains(query)
                                || blog.getContent().toLowerCase().contains(query)
                                || blog.getAuthor().toLowerCase().contains(query)) {
                            filtered.add(blog);
                        }
                    }
                }
                FilterResults results = new FilterResults();
                results.values = filtered;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                blogList.clear();
                if (results.values != null) {
                    blogList.addAll((List<Blog>) results.values);
                }
                notifyDataSetChanged();
            }
        };
    }

    static class BlogViewHolder extends RecyclerView.ViewHolder {
        TextView title, author, date, contentSnippet;
        ImageView thumbnail, editIcon, deleteIcon;

        public BlogViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.blogTitle);
            author = itemView.findViewById(R.id.blogAuthor);
            date = itemView.findViewById(R.id.blogDate);
            contentSnippet = itemView.findViewById(R.id.blogMeta);
            thumbnail = itemView.findViewById(R.id.blogImage);
            editIcon = itemView.findViewById(R.id.btnEdit);
            deleteIcon = itemView.findViewById(R.id.btnDelete);
        }
    }
}
