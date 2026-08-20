<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex align-items-center justify-content-center" style="min-height:100vh;">
<div class="text-center">
    <h1 class="display-4 text-danger">Oups !</h1>
    <p class="lead">
        <% if (request.getAttribute("errorMessage") != null) { %>
            <%= request.getAttribute("errorMessage") %>
        <% } else { %>
            Une erreur est survenue.
        <% } %>
    </p>
    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">Retour au tableau de bord</a>
</div>
</body>
</html>
