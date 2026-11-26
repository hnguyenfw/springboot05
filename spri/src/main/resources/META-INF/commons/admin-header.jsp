<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm mb-4">
    <div class="container">
        <a class="navbar-brand fw-semibold" href="${pageContext.request.contextPath}/admin/home">
            Admin Panel
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#adminNavbar">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="adminNavbar">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <a class="nav-link ${activeMenu == 'categories' ? 'active fw-semibold' : ''}"
                       href="${pageContext.request.contextPath}/admin/categories">
                        Quản lý Category
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${activeMenu == 'users' ? 'active fw-semibold' : ''}"
                       href="${pageContext.request.contextPath}/admin/users">
                        Quản lý User
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/home">
                        Trang chủ
                    </a>
                </li>
            </ul>
            <div class="d-flex align-items-center gap-3 text-light">
                <c:if test="${not empty sessionScope.user}">
                    <span class="small">
                        Xin chào, <strong><c:out value="${sessionScope.user.fullName != null && !empty sessionScope.user.fullName ? sessionScope.user.fullName : sessionScope.user.username}"/></strong>
                        (<span class="badge bg-info text-dark"><c:out value="${sessionScope.user.role}"/></span>)
                    </span>
                </c:if>
                <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/logout">
                    Đăng xuất
                </a>
            </div>
        </div>
    </div>
</nav>
