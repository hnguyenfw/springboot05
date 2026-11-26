<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm mb-4">
    <div class="container">
        <a class="navbar-brand fw-semibold" href="${pageContext.request.contextPath}/">Spri Shop</a>
        <div class="d-flex align-items-center gap-2">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <span class="text-white small me-2">
                        Xin chào, <strong><c:out value="${sessionScope.user.fullName != null && !empty sessionScope.user.fullName ? sessionScope.user.fullName : sessionScope.user.username}"/></strong>
                        (<c:out value="${sessionScope.user.role}"/>)
                    </span>
                    <c:if test="${sessionScope.user.role == 'ADMIN'}">
                        <a class="btn btn-warning btn-sm" href="${pageContext.request.contextPath}/admin/categories">Quản trị</a>
                    </c:if>
                    <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                    <a class="btn btn-light btn-sm" href="${pageContext.request.contextPath}/register">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</nav>
