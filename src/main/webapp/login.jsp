<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: linear-gradient(135deg,#0d3b66,#1b5e8c); min-height:100vh; display:flex; align-items:center; }
        .login-card { max-width:400px; margin:auto; border-radius:14px; }
    </style>
</head>
<body>
<div class="card login-card shadow p-4">
    <h3 class="text-center mb-1">MicroBank</h3>
    <p class="text-center text-muted mb-4">Gestion de microfinance</p>

    <% if (request.getAttribute("error") != null) { %>
    <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
    <% } %>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="mb-3">
            <label class="form-label">Identifiant</label>
            <input type="text" name="login" class="form-control" required autofocus>
        </div>
        <div class="mb-3">
            <label class="form-label">Mot de passe</label>
            <input type="password" name="password" class="form-control" required>
        </div>
        <button type="submit" class="btn btn-primary w-100">Se connecter</button>
    </form>
    <p class="text-center text-muted small mt-3">
        Compte de test : admin / admin123
    </p>
</div>
</body>
</html>
