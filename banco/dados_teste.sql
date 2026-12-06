-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE ordemservico_has_servico;
-- TRUNCATE ordemservico;
-- TRUNCATE veiculo;
-- TRUNCATE servico;
-- TRUNCATE cliente;
-- SET FOREIGN_KEY_CHECKS = 1;

-- 1) CLIENTES 
INSERT IGNORE INTO cliente (nome, cpf, telefone, email) VALUES
('Carlos Mendes',        '111.222.333-44', '(41) 99999-0001', 'carlos.mendes@email.com'),
('Ana Paula Souza',      '222.333.444-55', '(41) 99999-0002', 'ana.souza@email.com'),
('Roberto Lima',         '333.444.555-66', '(41) 99999-0003', 'roberto.lima@email.com'),
('Fernanda Alves',       '444.555.666-77', '(41) 99999-0004', 'fernanda.alves@email.com'),
('Marcos Oliveira',      '555.666.777-88', '(41) 99999-0005', 'marcos.oliveira@email.com'),
('Juliana Costa',        '666.777.888-99', '(41) 99999-0006', 'juliana.costa@email.com'),
('Pedro Henrique Rocha', '777.888.999-00', '(41) 99999-0007', 'pedro.rocha@email.com'),
('Luciana Martins',      '888.999.000-11', '(41) 99999-0008', 'luciana.martins@email.com');

-- 2) VEÍCULOS 
INSERT IGNORE INTO veiculo (placa, marca, modelo, ano, id_cliente)
SELECT t.placa, t.marca, t.modelo, t.ano, c.id_cliente
FROM (
    SELECT 'ABC1D23' AS placa, 'Fiat' AS marca, 'Uno' AS modelo, 2015 AS ano, '111.222.333-44' AS cpf
    UNION ALL SELECT 'DEF4G56', 'Volkswagen', 'Gol',      2018, '111.222.333-44'
    UNION ALL SELECT 'GHI7J89', 'Chevrolet',  'Onix',     2020, '222.333.444-55'
    UNION ALL SELECT 'EFG1H23', 'Fiat',       'Argo',     2020, '222.333.444-55'
    UNION ALL SELECT 'JKL0M12', 'Honda',      'Civic',    2012, '333.444.555-66'
    UNION ALL SELECT 'HIJ4K56', 'Volkswagen', 'Polo',     2022, '333.444.555-66'
    UNION ALL SELECT 'MNO3P45', 'Toyota',     'Corolla',  2022, '444.555.666-77'
    UNION ALL SELECT 'PQR6S78', 'Ford',       'Ka',       2017, '555.666.777-88'
    UNION ALL SELECT 'STU9V01', 'Hyundai',    'HB20',     2019, '555.666.777-88'
    UNION ALL SELECT 'VWX2Y34', 'Renault',    'Sandero',  2014, '666.777.888-99'
    UNION ALL SELECT 'YZA5B67', 'Jeep',       'Renegade', 2021, '777.888.999-00'
    UNION ALL SELECT 'BCD8E90', 'Nissan',     'Kicks',    2023, '888.999.000-11'
) t
JOIN cliente c ON c.cpf = t.cpf;

-- 3) SERVIÇOS (só insere os que ainda não existem pela descrição)
INSERT INTO servico (descricao, valor)
SELECT t.descricao, t.valor
FROM (
    SELECT 'Troca de óleo e filtro' AS descricao, 180.00 AS valor
    UNION ALL SELECT 'Alinhamento', 90.00
    UNION ALL SELECT 'Balanceamento', 80.00
    UNION ALL SELECT 'Revisão de freios', 250.00
    UNION ALL SELECT 'Troca de pastilhas de freio', 220.00
    UNION ALL SELECT 'Troca de bateria', 150.00
    UNION ALL SELECT 'Troca de correia dentada', 450.00
    UNION ALL SELECT 'Diagnóstico com scanner', 120.00
    UNION ALL SELECT 'Troca de filtro de ar', 60.00
    UNION ALL SELECT 'Troca de velas', 140.00
    UNION ALL SELECT 'Higienização do ar-condicionado', 160.00
    UNION ALL SELECT 'Troca de amortecedores', 520.00
) t
WHERE NOT EXISTS (SELECT 1 FROM servico s WHERE s.descricao = t.descricao);

-- 4) ORDENS DE SERVIÇO 
INSERT INTO ordemservico (data_abertura, data_fechamento, status, valor_total, id_veiculo)
SELECT t.abertura, t.fechamento, t.status, 0, v.id_veiculo
FROM (
    SELECT '2026-11-03' AS abertura, '2026-11-05' AS fechamento, 'concluida' AS status, 'ABC1D23' AS placa
    UNION ALL SELECT '2026-11-05', '2026-11-06', 'concluida',    'EFG1H23'
    UNION ALL SELECT '2026-11-10', NULL,         'aberta',       'DEF4G56'
    UNION ALL SELECT '2026-11-12', '2026-11-14', 'concluida',    'VWX2Y34'
    UNION ALL SELECT '2026-11-15', NULL,         'em_andamento', 'GHI7J89'
    UNION ALL SELECT '2026-11-18', '2026-11-19', 'cancelada',    'JKL0M12'
    UNION ALL SELECT '2026-11-20', NULL,         'aberta',       'PQR6S78'
    UNION ALL SELECT '2026-11-22', NULL,         'em_andamento', 'STU9V01'
    UNION ALL SELECT '2026-11-24', NULL,         'aberta',       'MNO3P45'
    UNION ALL SELECT '2026-11-25', NULL,         'aberta',       'YZA5B67'
    UNION ALL SELECT '2026-11-26', NULL,         'em_andamento', 'BCD8E90'
    UNION ALL SELECT '2026-11-27', '2026-11-28', 'cancelada',    'HIJ4K56'
    UNION ALL SELECT '2026-11-29', NULL,         'aberta',       'ABC1D23'
) t
JOIN veiculo v ON v.placa = t.placa
WHERE NOT EXISTS (
    SELECT 1 FROM ordemservico o
    WHERE o.id_veiculo = v.id_veiculo AND o.data_abertura = t.abertura
);

-- 5) SERVIÇOS DE CADA ORDEM (tabela ordemservico_has_servico)
-- valor_cobrado NULL = usa o preço do catálogo; com número = valor combinado.
-- A ordem de 24/11 (MNO3P45) fica SEM serviços de propósito.
INSERT INTO ordemservico_has_servico (id_ordemservico, id_servico, valor_cobrado)
SELECT o.id_ordemservico, s.id_servico, COALESCE(t.valor_cobrado, s.valor)
FROM (
    SELECT 'ABC1D23' AS placa, '2026-11-03' AS abertura, 'Troca de óleo e filtro' AS servico, NULL AS valor_cobrado
    UNION ALL SELECT 'ABC1D23', '2026-11-03', 'Balanceamento',                    NULL
    UNION ALL SELECT 'ABC1D23', '2026-11-03', 'Alinhamento',                      80.00
    UNION ALL SELECT 'EFG1H23', '2026-11-05', 'Troca de amortecedores',           NULL
    UNION ALL SELECT 'DEF4G56', '2026-11-10', 'Revisão de freios',                NULL
    UNION ALL SELECT 'DEF4G56', '2026-11-10', 'Troca de pastilhas de freio',      NULL
    UNION ALL SELECT 'VWX2Y34', '2026-11-12', 'Troca de correia dentada',         NULL
    UNION ALL SELECT 'VWX2Y34', '2026-11-12', 'Troca de velas',                   NULL
    UNION ALL SELECT 'GHI7J89', '2026-11-15', 'Diagnóstico com scanner',          NULL
    UNION ALL SELECT 'GHI7J89', '2026-11-15', 'Troca de bateria',                 NULL
    UNION ALL SELECT 'JKL0M12', '2026-11-18', 'Troca de correia dentada',         NULL
    UNION ALL SELECT 'PQR6S78', '2026-11-20', 'Troca de óleo e filtro',           NULL
    UNION ALL SELECT 'PQR6S78', '2026-11-20', 'Troca de filtro de ar',            NULL
    UNION ALL SELECT 'STU9V01', '2026-11-22', 'Alinhamento',                      NULL
    UNION ALL SELECT 'STU9V01', '2026-11-22', 'Balanceamento',                    NULL
    UNION ALL SELECT 'STU9V01', '2026-11-22', 'Higienização do ar-condicionado',  NULL
    UNION ALL SELECT 'YZA5B67', '2026-11-25', 'Diagnóstico com scanner',          NULL
    UNION ALL SELECT 'BCD8E90', '2026-11-26', 'Revisão de freios',                NULL
    UNION ALL SELECT 'BCD8E90', '2026-11-26', 'Troca de pastilhas de freio',      NULL
    UNION ALL SELECT 'BCD8E90', '2026-11-26', 'Balanceamento',                    NULL
    UNION ALL SELECT 'HIJ4K56', '2026-11-27', 'Troca de bateria',                 NULL
    UNION ALL SELECT 'ABC1D23', '2026-11-29', 'Troca de velas',                   NULL
    UNION ALL SELECT 'ABC1D23', '2026-11-29', 'Troca de filtro de ar',            NULL
) t
JOIN veiculo v ON v.placa = t.placa
JOIN ordemservico o ON o.id_veiculo = v.id_veiculo AND o.data_abertura = t.abertura
JOIN servico s ON s.descricao = t.servico
WHERE NOT EXISTS (
    SELECT 1 FROM ordemservico_has_servico x
    WHERE x.id_ordemservico = o.id_ordemservico AND x.id_servico = s.id_servico
);

-- 6) VALOR TOTAL de cada ordem = soma dos valores cobrados
-- (o WHERE usa a chave primária para não esbarrar no "Safe Updates" do Workbench)
UPDATE ordemservico o
SET valor_total = (
    SELECT COALESCE(SUM(i.valor_cobrado), 0)
    FROM ordemservico_has_servico i
    WHERE i.id_ordemservico = o.id_ordemservico
)
WHERE o.id_ordemservico > 0;

-- 7) CONFERÊNCIA: deve listar 13 ordens com os totais abaixo.
--    03/11 ABC1D23 = 340,00   05/11 EFG1H23 = 520,00   10/11 DEF4G56 = 470,00
--    12/11 VWX2Y34 = 590,00   15/11 GHI7J89 = 270,00   18/11 JKL0M12 = 450,00
--    20/11 PQR6S78 = 240,00   22/11 STU9V01 = 330,00   24/11 MNO3P45 =   0,00
--    25/11 YZA5B67 = 120,00   26/11 BCD8E90 = 550,00   27/11 HIJ4K56 = 150,00
--    29/11 ABC1D23 = 200,00
SELECT o.id_ordemservico AS id, c.nome AS cliente, v.placa, v.modelo,
       o.data_abertura, o.data_fechamento, o.status, o.valor_total
FROM ordemservico o
JOIN veiculo v ON v.id_veiculo = o.id_veiculo
JOIN cliente c ON c.id_cliente = v.id_cliente
ORDER BY o.data_abertura, o.id_ordemservico;
