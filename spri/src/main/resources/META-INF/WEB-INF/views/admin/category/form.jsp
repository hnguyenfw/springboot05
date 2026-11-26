<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>${isEdit ? 'Cập nhật Category' : 'Thêm mới Category'}</title>
</head>
<body>
<c:set var="activeMenu" value="categories" scope="request"/>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-6">
            <div class="card border-0 shadow-sm">
                <div class="card-body p-4">
                    <h3 class="fw-bold mb-4">${isEdit ? 'Cập nhật Category' : 'Thêm mới Category'}</h3>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2"><c:out value="${error}"/></div>
                    </c:if>

                    <c:choose>
                        <c:when test="${isEdit}">
                            <c:set var="formAction" value="${pageContext.request.contextPath}/admin/categories/edit/${category.id}"/>
                        </c:when>
                        <c:otherwise>
                            <c:set var="formAction" value="${pageContext.request.contextPath}/admin/categories/add"/>
                        </c:otherwise>
                    </c:choose>

                    <form action="${formAction}" method="post" enctype="multipart/form-data">
                        <div class="mb-3">
                            <label for="categoryName" class="form-label">Tên danh mục <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="categoryName" name="categoryName"
                                   value="<c:out value='${category.categoryName}'/>" required>
                        </div>

                        <div class="mb-3">
                            <label for="iconFile" class="form-label">Hình ảnh / Icon (upload file)</label>
                            <input type="file" class="form-control" id="iconFile" name="iconFile" accept="image/*">
                            <input type="hidden" name="icons" value="<c:out value='${category.icons}'/>">
                            <c:if test="${not empty category.icons}">
                                <div class="mt-2 d-flex align-items-center gap-2">
                                    <img src="${pageContext.request.contextPath}/uploads/${category.icons}"
                                         alt="Current icon"
                                         class="rounded border"
                                         style="width: 48px; height: 48px; object-fit: cover;">
                                    <span class="small text-muted">File hiện tại: <c:out value="${category.icons}"/></span>
                                </div>
                            </c:if>
                        </div>

                        <div class="mb-4 form-check">
                            <input type="hidden" name="_status" value="on">
                            <input type="checkbox" class="form-check-input" id="status" name="status" value="true"
                                   ${category.status ? 'checked' : ''}>
                            <label class="form-check-label" for="status">Hoạt động</label>
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="${pageContext.request.contextPath}/admin/categories" class="btn btn-outline-secondary">
                                Quay lại
                            </a>
                            <button type="submit" class="btn btn-primary">
                                ${isEdit ? 'Lưu cập nhật' : 'Thêm danh mục'}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
