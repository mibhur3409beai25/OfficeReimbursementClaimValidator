package service;

import dao.CategoryDAO;
import model.Category;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryService {
    private final CategoryDAO dao = new CategoryDAO();
    private final Map<Integer, Category> categories = new HashMap<>();

    public Category register(String name, double limit) throws SQLException {
        if (name == null || name.trim().isEmpty() || limit <= 0)
            throw new IllegalArgumentException("Enter a category name and a positive limit.");
        Category c = new Category(0, name.trim(), limit);
        dao.insert(c);
        categories.put(c.getCategoryId(), c);
        return c;
    }

    public Category find(int id) throws SQLException {
        if (!categories.containsKey(id)) {
            Category c = dao.findById(id);
            if (c != null) categories.put(id, c);
        }
        return categories.get(id);
    }

    public List<Category> list() throws SQLException {
        List<Category> all = dao.findAll();
        for (Category c : all) categories.put(c.getCategoryId(), c);
        return all;
    }
}
