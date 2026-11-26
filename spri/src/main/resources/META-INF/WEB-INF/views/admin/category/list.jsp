<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Quản lý Category</title>
</head>
<body>
<c:set var="activeMenu" value="categories" scope="request"/>
<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h3 class="fw-bold mb-0">Quản lý Category</h3>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/categories/searchpaginated" class="btn btn-outline-secondary">
                Tìm kiếm phân trang
            </a>
            <a href="${pageContext.request.contextPath}/admin/categories/add" class="btn btn-primary">
                + Thêm danh mục
            </a>
        </div>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-info alert-dismissible fade show" role="alert">
            <c:out value="${message}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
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
            <div class="row g-2 align-items-center justify-content-between">
                <div class="col-md-8">
                    <c:choose>
                        <c:when test="${searchPaginated}">
                            <form action="${pageContext.request.contextPath}/admin/categories/searchpaginated" method="get" class="row g-2 align-items-center">
                                <div class="col-sm-8">
                                    <input type="text" name="name" id="name" class="form-control"
                                           placeholder="Nhập từ khóa để tìm..."
                                           value="<c:out value='${name}'/>">
                                </div>
                                <div class="col-auto">
                                    <input type="hidden" name="size" value="${categoryPage.size}">
                                    <button type="submit" class="btn btn-outline-primary">Search</button>
                                </div>
                                <c:if test="${not empty name}">
                                    <div class="col-auto">
                                        <a href="${pageContext.request.contextPath}/admin/categories/searchpaginated" class="btn btn-outline-secondary">Xóa lọc</a>
                                    </div>
                                </c:if>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <form action="${pageContext.request.contextPath}/admin/categories" method="get" class="row g-2 align-items-center">
                                <div class="col-sm-8">
                                    <input type="text" name="keyword" class="form-control"
                                           placeholder="Tìm theo tên danh mục..."
                                           value="<c:out value='${keyword}'/>">
                                </div>
                                <div class="col-auto">
                                    <input type="hidden" name="size" value="${size}">
                                    <button type="submit" class="btn btn-outline-primary">Tìm kiếm</button>
                                </div>
                                <c:if test="${not empty keyword}">
                                    <div class="col-auto">
                                        <a href="${pageContext.request.contextPath}/admin/categories" class="btn btn-outline-secondary">Xóa lọc</a>
                                    </div>
                                </c:if>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="col-md-4 d-flex justify-content-md-end">
                    <form action="${pageContext.request.contextPath}${searchPaginated ? '/admin/categories/searchpaginated' : '/admin/categories'}"
                          method="get" class="d-flex align-items-center gap-2">
                        <c:choose>
                            <c:when test="${searchPaginated}">
                                <input type="hidden" name="name" value="<c:out value='${name}'/>">
                            </c:when>
                            <c:otherwise>
                                <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">
                            </c:otherwise>
                        </c:choose>
                        <label for="size" class="small text-muted text-nowrap mb-0">Page size:</label>
                        <select name="size" id="size" class="form-select form-select-sm" style="width: auto;" onchange="this.form.submit()">
                            <option ${categoryPage.size == 3 ? 'selected' : ''} value="3">3</option>
                            <option ${categoryPage.size == 5 ? 'selected' : ''} value="5">5</option>
                            <option ${categoryPage.size == 10 ? 'selected' : ''} value="10">10</option>
                            <option ${categoryPage.size == 15 ? 'selected' : ''} value="15">15</option>
                            <option ${categoryPage.size == 20 ? 'selected' : ''} value="20">20</option>
                        </select>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <c:choose>
                <c:when test="${!categoryPage.hasContent()}">
                    <div class="p-4 text-center text-muted">
                        Không tìm thấy danh mục nào phù hợp.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                            <tr>
                                <th>STT</th>
                                <th>ID</th>
                                <th>Images</th>
                                <th>Category name</th>
                                <th>Status</th>
                                <th class="text-end">Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="cat" items="${categoryPage.content}" varStatus="STT">
                                <tr>
                                    <td>${categoryPage.number * categoryPage.size + STT.index + 1}</td>
                                    <td>${cat.id}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty cat.images}">
                                                <img src="${pageContext.request.contextPath}/uploads/${cat.images}"
                                                     alt="<c:out value='${cat.name}'/>"
                                                     class="rounded border"
                                                     style="width: 44px; height: 44px; object-fit: cover;">
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted small">Không có</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><c:out value="${cat.name}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${cat.status}">
                                                <span class="badge bg-success">Hoạt động</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-secondary">Ẩn</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/admin/categories/edit/${cat.id}"
                                           class="btn btn-sm btn-outline-warning">Sửa</a>
                                        <a href="${pageContext.request.contextPath}/admin/categories/delete/${cat.id}"
                                           class="btn btn-sm btn-outline-danger"
                                           onclick="return confirm('Bạn có chắc muốn xóa danh mục này?');">Xóa</a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <c:if test="${categoryPage.totalPages > 0}">
            <div class="card-footer bg-white d-flex justify-content-between align-items-center">
                <div class="small text-muted">
                    Trang ${categoryPage.number + 1} / ${categoryPage.totalPages} (Tổng: ${categoryPage.totalElements} bản ghi)
                </div>

                <c:choose>
                    <c:when test="${searchPaginated}">
                        <c:if test="${categoryPage.totalPages > 1}">
                            <nav aria-label="Phân trang danh mục">
                                <ul class="pagination pagination-sm mb-0">
                                    <c:forEach items="${pageNumbers}" var="pageNumber">
                                        <c:url var="spUrl" value="/admin/categories/searchpaginated">
                                            <c:param name="page" value="${pageNumber}"/>
                                            <c:param name="size" value="${categoryPage.size}"/>
                                            <c:if test="${not empty name}">
                                                <c:param name="name" value="${name}"/>
                                            </c:if>
                                        </c:url>
                                        <li class="page-item ${pageNumber == categoryPage.number + 1 ? 'active' : ''}">
                                            <a class="page-link" href="${spUrl}">${pageNumber}</a>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </nav>
                        </c:if>
                    </c:when>
                    <c:otherwise>
                        <nav aria-label="Phân trang danh mục">
                            <ul class="pagination pagination-sm mb-0">
                                <li class="page-item ${currentPage == 0 ? 'disabled' : ''}">
                                    <c:url var="prevUrl" value="/admin/categories">
                                        <c:param name="page" value="${currentPage - 1}"/>
                                        <c:param name="size" value="${size}"/>
                                        <c:if test="${not empty keyword}">
                                            <c:param name="keyword" value="${keyword}"/>
                                        </c:if>
                                    </c:url>
                                    <a class="page-link" href="${prevUrl}">Trước</a>
                                </li>

                                <c:forEach var="i" begin="0" end="${totalPages - 1}">
                                    <c:url var="pageUrl" value="/admin/categories">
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
                                    <c:url var="nextUrl" value="/admin/categories">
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
                    </c:otherwise>
                </c:choose>
            </div>
        </c:if>
    </div>
</div>
</body>
</html>
