-- Ejecuta estas consultas en ms_catalogo después de arrancar Catálogo.
SELECT current_database() AS base, current_user AS usuario;

-- Filtra por el nombre usado en la solicitud POST de la guía.
SELECT id, nombre
FROM public.categoria
WHERE nombre = 'Categoría prueba IntelliJ'
ORDER BY id DESC;
