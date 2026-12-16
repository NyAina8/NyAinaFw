<?php
declare(strict_types=1);

$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
if (is_string($path) && preg_match('#^/patients/([1-9][0-9]*)/?$#', $path, $matches)) {
    $_GET['id'] = $matches[1];
    require __DIR__ . '/index.php';
    return true;
}
return false;
