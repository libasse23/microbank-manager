<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark px-3">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">MicroBank</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMain">
        <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navMain">
        <ul class="navbar-nav me-auto">
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dashboard">Tableau de bord</a></li>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/clients">Clients</a></li>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/accounts">Comptes</a></li>
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/operations/search">Recherche avancée</a></li>
            <c:if test="${sessionScope.user.role == 'ADMIN'}">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/agences">Agences</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/users">Utilisateurs</a></li>
            </c:if>
        </ul>
        <span class="navbar-text text-light me-3">
            <c:out value="${sessionScope.user.nomComplet}"/> (<c:out value="${sessionScope.user.role}"/>)
        </span>
        <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/logout">Déconnexion</a>
    </div>
</nav>
<div class="container my-4">
