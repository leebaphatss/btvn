package com.example.library;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "BookServlet", urlPatterns = {"/books"})
public class BookServlet extends HttpServlet {
    private static final String REPO_KEY = "BOOK_REPOSITORY";

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        ServletContext context = config.getServletContext();
        synchronized (context) {
            if (context.getAttribute(REPO_KEY) == null) {
                context.setAttribute(REPO_KEY, new BookRepository());
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        renderPage(resp, null, null, getRepo());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String message;
        List<Book> result = null;

        switch (action == null ? "" : action) {
            case "add":
                message = handleAdd(req);
                break;
            case "delete":
                message = handleDelete(req);
                break;
            case "update":
                message = handleUpdate(req);
                break;
            case "findProgramming":
                result = getRepo().findTitleContainsProgramming();
                message = "Sách chứa từ 'Lập trình' (không phân biệt hoa thường)";
                break;
            case "filterPrice":
                result = handleFilterPrice(req);
                message = "Danh sách theo giá";
                break;
            case "findAuthors":
                result = handleFindAuthors(req);
                message = "Sách của các tác giả đã nhập";
                break;
            default:
                message = "Hành động không hợp lệ";
                break;
        }

        renderPage(resp, message, result, getRepo());
    }

    private String handleAdd(HttpServletRequest req) {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            String title = req.getParameter("title");
            String author = req.getParameter("author");
            double price = Double.parseDouble(req.getParameter("price"));
            getRepo().add(new Book(id, title, author, price));
            return "Đã thêm/cập nhật sách";
        } catch (Exception e) {
            return "Không hợp lệ: " + e.getMessage();
        }
    }

    private String handleDelete(HttpServletRequest req) {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean removed = getRepo().remove(id);
            return removed ? "Đã xóa" : "Không tìm thấy";
        } catch (NumberFormatException e) {
            return "ID không hợp lệ";
        }
    }

    private String handleUpdate(HttpServletRequest req) {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            String title = req.getParameter("title");
            String author = req.getParameter("author");
            double price = Double.parseDouble(req.getParameter("price"));
            boolean ok = getRepo().update(new Book(id, title, author, price));
            return ok ? "Đã thay đổi" : "Không tìm thấy";
        } catch (Exception e) {
            return "Không hợp lệ: " + e.getMessage();
        }
    }

    private List<Book> handleFilterPrice(HttpServletRequest req) {
        try {
            int limit = Integer.parseInt(req.getParameter("limit"));
            double price = Double.parseDouble(req.getParameter("price"));
            return getRepo().findCheaperOrEqual(limit, price);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private List<Book> handleFindAuthors(HttpServletRequest req) {
        String raw = req.getParameter("authors");
        if (raw == null || raw.isBlank()) {
            return new ArrayList<>();
        }
        String[] tokens = raw.split("[,\n]");
        List<String> authors = new ArrayList<>();
        for (String token : tokens) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                authors.add(trimmed);
            }
        }
        return getRepo().findByAuthors(authors);
    }

    private BookRepository getRepo() {
        return (BookRepository) getServletContext().getAttribute(REPO_KEY);
    }

    private void renderPage(HttpServletResponse resp, String message, List<Book> result, BookRepository repo) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"vi\">");
            out.println("<head><meta charset=\"UTF-8\"/><title>Quản lý sách</title>" + styleBlock() + "</head>");
            out.println("<body><div class='page'>");
            out.println("<header class='page__header'><div><p class='eyebrow'>Library WebApp</p><h1>Quản lý sách</h1></div><div class='status-chip'>Jakarta Servlet</div></header>");
            if (message != null) {
                out.println("<div class=\"message\">" + escape(message) + "</div>");
            }

            out.println("<section class='card'><div class='card__title'>Danh sách hiện có</div>");
            renderTable(out, repo.findAll());
            out.println("</section>");

            out.println("<section class='card'><div class='card__title'>Thêm sách</div>");
            renderForm(out, "add", "Thêm / Ghi đè", true);
            out.println("</section>");

            out.println("<section class='card'><div class='card__title'>Xóa sách</div>");
            out.println("<form method='post' class='form-grid'>" +
                    "<input type='hidden' name='action' value='delete'/>" +
                    "<div class='form-control'><label>ID</label><input name='id' required type='number'/></div>" +
                    "<div class='form-control form-control--action'><button type='submit'>Xóa</button></div>" +
                    "</form>");
            out.println("</section>");

            out.println("<section class='card'><div class='card__title'>Thay đổi sách</div>");
            renderForm(out, "update", "Cập nhật", true);
            out.println("</section>");

            out.println("<section class='card'><div class='card__title'>Tìm tiêu đề chứa 'Lập trình'</div>");
            out.println("<form method='post' class='form-inline'>" +
                    "<input type='hidden' name='action' value='findProgramming'/>" +
                    "<div class='form-control form-control--action'><button type='submit'>Tìm</button></div></form>");
            out.println("</section>");

            out.println("<section class='card'><div class='card__title'>Lấy tối đa K sách giá <= P</div>");
            out.println("<form method='post' class='form-grid'>" +
                    "<input type='hidden' name='action' value='filterPrice'/>" +
                    "<div class='form-control'><label>K</label><input name='limit' type='number' min='1' required/></div>" +
                    "<div class='form-control'><label>P</label><input name='price' type='number' step='0.01' min='0' required/></div>" +
                    "<div class='form-control form-control--action'><button type='submit'>Lọc</button></div>" +
                    "</form>");
            out.println("</section>");

            out.println("<section class='card'><div class='card__title'>Danh sách tác giả</div>");
            out.println("<form method='post' class='form-grid'>" +
                    "<input type='hidden' name='action' value='findAuthors'/>" +
                    "<div class='form-control form-control--full'><label>Nhập tác giả (phẩy hoặc xuống dòng)</label>" +
                    "<textarea name='authors' rows='3' placeholder='Nguyen Van A, Tran Thi B'></textarea></div>" +
                    "<div class='form-control form-control--action'><button type='submit'>Tìm sách</button></div>" +
                    "</form>");
            out.println("</section>");

            if (result != null) {
                out.println("<section class='card'><div class='card__title'>Kết quả</div>");
                renderTable(out, result);
                out.println("</section>");
            }

            out.println("</div></body></html>");
        }
    }

    private void renderTable(PrintWriter out, List<Book> data) {
        if (data.isEmpty()) {
            out.println("<p>Không có dữ liệu</p>");
            return;
        }
        out.println("<table class='table'><thead><tr><th>ID</th><th>Tên sách</th><th>Tác giả</th><th>Giá</th></tr></thead><tbody>");
        for (Book b : data) {
            out.println("<tr><td>" + b.getId() + "</td><td>" + escape(b.getTitle()) + "</td><td>" + escape(b.getAuthor()) + "</td><td class='numeric'>" + formatPrice(b.getPrice()) + "</td></tr>");
        }
        out.println("</tbody></table>");
    }

    private void renderForm(PrintWriter out, String action, String buttonLabel, boolean includeText) {
        out.println("<form method='post' class='form-grid'>" +
                "<input type='hidden' name='action' value='" + action + "'/>" +
                "<div class='form-control'><label>ID</label><input name='id' type='number' required/></div>");
        if (includeText) {
            out.println("<div class='form-control'><label>Tên sách</label><input name='title' required/></div>");
            out.println("<div class='form-control'><label>Tác giả</label><input name='author' required/></div>");
            out.println("<div class='form-control'><label>Giá</label><input name='price' type='number' step='0.01' min='0' required/></div>");
        }
        out.println("<div class='form-control form-control--action'><button type='submit'>" + buttonLabel + "</button></div></form>");
    }

    private String escape(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String formatPrice(double price) {
        return String.format("%.2f", price);
    }

    private String styleBlock() {
        return "<style>" +
                ":root{--bg:#f7f8fa;--card:#ffffff;--line:#e5e7eb;--text:#0f172a;--muted:#475569;--accent:#2563eb;--accent-soft:#e0e7ff;}" +
                "*{box-sizing:border-box;}body{font-family:Arial, sans-serif;background:var(--bg);color:var(--text);margin:0;}" +
                ".page{max-width:1040px;margin:28px auto;padding:0 18px 32px;}" +
                ".page__header{display:flex;align-items:center;justify-content:space-between;margin-bottom:16px;}" +
                ".eyebrow{margin:0;color:var(--muted);font-size:13px;letter-spacing:0.02em;text-transform:uppercase;}" +
                "h1{margin:4px 0 0;font-size:26px;}" +
                ".status-chip{padding:6px 10px;border:1px solid var(--line);border-radius:999px;font-size:13px;color:var(--muted);background:var(--card);}" +
                "section.card{background:var(--card);border:1px solid var(--line);border-radius:10px;padding:16px 16px 12px;margin-bottom:14px;box-shadow:0 4px 14px rgba(15,23,42,0.04);}" +
                ".card__title{font-weight:600;margin:0 0 12px;font-size:16px;}" +
                ".message{padding:12px 14px;margin:0 0 16px;border-radius:10px;background:var(--accent-soft);border:1px solid #c7d2fe;color:#1e3a8a;}" +
                ".form-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:12px 14px;align-items:end;}" +
                ".form-inline{display:flex;gap:12px;align-items:center;}" +
                ".form-control{display:flex;flex-direction:column;gap:6px;}" +
                ".form-control--action{align-self:flex-end;}" +
                ".form-control--full{grid-column:1/-1;}" +
                "label{font-size:13px;color:var(--muted);font-weight:600;}" +
                "input,textarea,button{font:inherit;}" +
                "input,textarea{padding:9px 10px;border:1px solid var(--line);border-radius:8px;background:#fff;transition:border-color 0.15s,box-shadow 0.15s;}" +
                "input:focus,textarea:focus{outline:none;border-color:var(--accent);box-shadow:0 0 0 3px rgba(37,99,235,0.14);}" +
                "button{padding:10px 14px;border:none;border-radius:8px;background:var(--accent);color:#fff;font-weight:600;cursor:pointer;transition:background 0.15s,transform 0.1s;}" +
                "button:hover{background:#1d4ed8;}button:active{transform:translateY(1px);}" +
                ".table{border-collapse:collapse;width:100%;} .table th,.table td{border:1px solid var(--line);padding:10px 12px;text-align:left;}" +
                ".table thead{background:#f1f5f9;} .table tbody tr:nth-child(even){background:#fff;} .table tbody tr:nth-child(odd){background:#f8fafc;}" +
                ".numeric{text-align:right;}" +
                "</style>";
    }
}
