-- Somente no ambiente de demonstração. Vínculos Microsoft já existentes ficam intactos.
UPDATE usuarios
SET email = REPLACE(email, '@foursys.com.br', '@example.invalid')
WHERE microsoft_tenant_id IS NULL AND microsoft_object_id IS NULL
  AND email LIKE '%@foursys.com.br';
