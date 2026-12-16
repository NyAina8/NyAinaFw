<?php
declare(strict_types=1);

// Apache routes /patients/{id} here. The API checks existence; Java protects the detail page.
$id = filter_var($_GET['id'] ?? null, FILTER_VALIDATE_INT);
if ($id === false || $id === null || $id < 1) {
    http_response_code(400);
    exit('Patient invalide');
}
$base = rtrim(getenv('SANTE_APP_BASE_URL') ?: 'http://localhost:8080/sante', '/');
$token = getenv('SANTE_API_TOKEN');
if ($token === false || $token === '') {
    http_response_code(503);
    exit('API non configuree');
}
$request = curl_init($base . '/api/patients/detail?id=' . $id);
if ($request === false) {
    http_response_code(502);
    exit('API indisponible');
}
curl_setopt_array($request, [
    CURLOPT_RETURNTRANSFER => true,
    CURLOPT_FOLLOWLOCATION => false,
    CURLOPT_CONNECTTIMEOUT => 3,
    CURLOPT_TIMEOUT => 5,
    CURLOPT_HTTPHEADER => ['Authorization: Bearer ' . $token, 'Accept: application/json'],
]);
$body = curl_exec($request);
$status = curl_getinfo($request, CURLINFO_HTTP_CODE);
curl_close($request);
if ($body === false || $status !== 200) {
    http_response_code(502);
    exit('API indisponible');
}
$patient = json_decode($body, true);
if (!is_array($patient) || !isset($patient['id']) || (int) $patient['id'] !== $id) {
    http_response_code(404);
    exit('Patient introuvable');
}
header('Location: ' . $base . '/patients/detail?id=' . $id, true, 302);
exit;
