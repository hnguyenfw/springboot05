<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Trang quản trị</title>
</head>
<body>
<div class="container">
    <div class="card border-0 shadow-sm">
        <div class="card-body p-4">
            <h2 class="fw-bold mb-3">Bảng điều khiển quản trị</h2>
            <p class="text-muted mb-4">Chọn phân hệ quản lý bên dưới để thao tác CRUD, tìm kiếm và phân trang.</p>
            <div class="d-flex gap-3">
                <a href="${pageContext.request.contextPath}/admin/categories" class="btn btn-primary">
                    Quản lý Category
                </a>
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-primary">
                    Quản lý User
                </a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
