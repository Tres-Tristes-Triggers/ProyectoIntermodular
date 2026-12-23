-- Avatares dibujados para las personas ficticias (fotos/NIP.jpg). Solo a quien no tenga foto.
UPDATE usuario u
SET foto = pg_read_binary_file('/database/desarrollo/fotos/' || archivo)
FROM pg_ls_dir('/database/desarrollo/fotos') AS archivo
WHERE archivo = u.nip || '.jpg'
  AND u.foto IS NULL;
