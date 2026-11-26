<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Trang chủ</title>
</head>
<body>
<div class="container">
    <c:if test="${not empty error}">
        <div class="alert alert-danger"><c:out value="${error}"/></div>
    </c:if>
    <c:if test="${not empty success}">
        <div class="alert alert-success"><c:out value="${success}"/></div>
    </c:if>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-4">
            <h2 class="fw-bold mb-3">Trang chủ hệ thống</h2>
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <p class="mb-2">Bạn đang đăng nhập với tài khoản: <strong><c:out value="${sessionScope.user.username}"/></strong></p>
                    <p class="mb-2">Email: <c:out value="${sessionScope.user.email}"/></p>
                    <p class="mb-0">Vai trò: <span class="badge bg-secondary"><c:out value="${sessionScope.user.role}"/></span></p>
                </c:when>
                <c:otherwise>
                    <p class="text-muted mb-0">Vui lòng đăng nhập hoặc đăng ký để sử dụng đầy đủ tính năng.</p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>
</body>
</html>
