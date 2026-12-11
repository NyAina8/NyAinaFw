<?php
declare(strict_types=1);

// Apache route /patients/{id} here; the Java application enforces authentication.
$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
if ($id === false || $id === null || $id < 1) {
    http_response_code(400);
    exit('Patient invalide');
}
$base = rtrim(getenv('SANTE_APP_BASE_URL') ?: 'http://localhost:8080/sante', '/');
header('Location: ' . $base . '/patients/detail?id=' . $id, true, 302);
exit;
