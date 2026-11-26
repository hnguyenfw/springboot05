<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Quản lý User</title>
</head>
<body>
<c:set var="activeMenu" value="users" scope="request"/>
<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="fw-bold mb-0">Quản lý User</h3>
        <a href="${pageContext.request.contextPath}/admin/users/add" class="btn btn-primary">
            + Thêm người dùng
        </a>
    </div>

    <c:if test="${not empty success}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${success}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/admin/users" method="get" class="row g-2 align-items-center">
                <div class="col-md-6">
                    <input type="text" name="keyword" class="form-control"
                           placeholder="Tìm theo username, họ tên hoặc email..."
                           value="<c:out value='${keyword}'/>">
                </div>
                <div class="col-auto">
                    <input type="hidden" name="size" value="${size}">
                    <button type="submit" class="btn btn-outline-primary">Tìm kiếm</button>
                </div>
                <c:if test="${not empty keyword}">
                    <div class="col-auto">
                        <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary">Xóa lọc</a>
                    </div>
                </c:if>
            </form>
        </div>
    </div>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <c:choose>
                <c:when test="${userPage.totalElements == 0}">
                    <div class="p-4 text-center text-muted">
                        Không tìm thấy người dùng nào phù hợp.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                            <tr>
                                <th>ID</th>
                                <th>Username</th>
                                <th>Họ và tên</th>
                                <th>Email</th>
                                <th>SĐT</th>
                                <th>Vai trò</th>
                                <th>Trạng thái</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="u" items="${userPage.content}">
                                <tr>
                                    <td>${u.id}</td>
                                    <td class="fw-semibold"><c:out value="${u.username}"/></td>
                                    <td><c:out value="${u.fullName}"/></td>
                                    <td><c:out value="${u.email}"/></td>
                                    <td><c:out value="${u.phone}"/></td>
                                    <td>
                                        <span class="badge ${u.role == 'ADMIN' ? 'bg-danger' : 'bg-info text-dark'}">
                                            <c:out value="${u.role}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${u.active}">
                                                <span class="badge bg-success">Hoạt động</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-secondary">Khóa</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/admin/users/edit/${u.id}"
                                           class="btn btn-sm btn-outline-warning">Sửa</a>
                                        <a href="${pageContext.request.contextPath}/admin/users/delete/${u.id}"
                                           class="btn btn-sm btn-outline-danger"
                                           onclick="return confirm('Bạn có chắc muốn xóa người dùng này?');">Xóa</a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <c:if test="${totalPages > 0}">
            <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                <div class="small text-muted">
                    Trang ${currentPage + 1} / ${totalPages} (Tổng: ${userPage.totalElements} bản ghi)
                </div>
                <nav aria-label="Phân trang người dùng">
                    <ul class="pagination pagination-sm mb-0">
                        <li class="page-item ${currentPage == 0 ? 'disabled' : ''}">
                            <c:url var="prevUrl" value="/admin/users">
                                <c:param name="page" value="${currentPage - 1}"/>
                                <c:param name="size" value="${size}"/>
                                <c:if test="${not empty keyword}">
                                    <c:param name="keyword" value="${keyword}"/>
                                </c:if>
                            </c:url>
                            <a class="page-link" href="${prevUrl}">Trước</a>
                        </li>

                        <c:forEach var="i" begin="0" end="${totalPages - 1}">
                            <c:url var="pageUrl" value="/admin/users">
                                <c:param name="page" value="${i}"/>
                                <c:param name="size" value="${size}"/>
                                <c:if test="${not empty keyword}">
                                    <c:param name="keyword" value="${keyword}"/>
                                </c:if>
                            </c:url>
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageUrl}">${i + 1}</a>
                            </li>
                        </c:forEach>

                        <li class="page-item ${currentPage + 1 >= totalPages ? 'disabled' : ''}">
                            <c:url var="nextUrl" value="/admin/users">
                                <c:param name="page" value="${currentPage + 1}"/>
                                <c:param name="size" value="${size}"/>
                                <c:if test="${not empty keyword}">
                                    <c:param name="keyword" value="${keyword}"/>
                                </c:if>
                            </c:url>
                            <a class="page-link" href="${nextUrl}">Sau</a>
                        </li>
                    </ul>
                </nav>
            </div>
        </c:if>
    </div>
</div>
</body>
</html>
