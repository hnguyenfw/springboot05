<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>${isEdit ? 'Cập nhật User' : 'Thêm mới User'}</title>
</head>
<body>
<c:set var="activeMenu" value="users" scope="request"/>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-6">
            <div class="card border-0 shadow-sm">
                <div class="card-body p-4">
                    <h3 class="fw-bold mb-4">${isEdit ? 'Cập nhật User' : 'Thêm mới User'}</h3>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2"><c:out value="${error}"/></div>
                    </c:if>

                    <c:choose>
                        <c:when test="${isEdit}">
                            <c:set var="formAction" value="${pageContext.request.contextPath}/admin/users/edit/${userForm.id}"/>
                        </c:when>
                        <c:otherwise>
                            <c:set var="formAction" value="${pageContext.request.contextPath}/admin/users/add"/>
                        </c:otherwise>
                    </c:choose>

                    <form action="${formAction}" method="post">
                        <div class="mb-3">
                            <label for="username" class="form-label">Tên đăng nhập <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="username" name="username"
                                   value="<c:out value='${userForm.username}'/>" required>
                        </div>

                        <div class="mb-3">
                            <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
                            <input type="email" class="form-control" id="email" name="email"
                                   value="<c:out value='${userForm.email}'/>" required>
                        </div>

                        <div class="mb-3">
                            <label for="password" class="form-label">
                                Mật khẩu
                                <c:if test="${not isEdit}"><span class="text-danger">*</span></c:if>
                            </label>
                            <input type="password" class="form-control" id="password" name="password"
                                   placeholder="${isEdit ? 'Để trống nếu giữ nguyên mật khẩu cũ' : 'Nhập mật khẩu'}"
                                   ${isEdit ? '' : 'required'}>
                        </div>

                        <div class="mb-3">
                            <label for="fullName" class="form-label">Họ và tên</label>
                            <input type="text" class="form-control" id="fullName" name="fullName"
                                   value="<c:out value='${userForm.fullName}'/>">
                        </div>

                        <div class="mb-3">
                            <label for="phone" class="form-label">Số điện thoại</label>
                            <input type="text" class="form-control" id="phone" name="phone"
                                   value="<c:out value='${userForm.phone}'/>">
                        </div>

                        <div class="mb-3">
                            <label for="role" class="form-label">Vai trò</label>
                            <select class="form-select" id="role" name="role">
                                <option value="USER" ${userForm.role != 'ADMIN' ? 'selected' : ''}>USER</option>
                                <option value="ADMIN" ${userForm.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                            </select>
                        </div>

                        <div class="mb-4 form-check">
                            <input type="hidden" name="_active" value="on">
                            <input type="checkbox" class="form-check-input" id="active" name="active" value="true"
                                   ${userForm.active ? 'checked' : ''}>
                            <label class="form-check-label" for="active">Kích hoạt tài khoản</label>
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary">
                                Quay lại
                            </a>
                            <button type="submit" class="btn btn-primary">
                                ${isEdit ? 'Lưu cập nhật' : 'Thêm người dùng'}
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
