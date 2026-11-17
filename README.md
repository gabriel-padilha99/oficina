# Oficina

Sistema de gerenciamento de oficina mecânica, desenvolvido para a disciplina
de Programação Orientada a Objetos (IFPR).

## Tecnologias
- Java (JDK 22)
- Maven
- MySQL
- Swing (NetBeans)

## Banco de dados
![Diagrama do banco](banco/diagrama.png)

## Como rodar
1. Abra o MySQL Workbench e importe `banco/oficina.sql`
   (Server > Data Import > Import from Self-Contained File).
2. Ajuste usuário e senha na classe `Conexao`.
3. Abra o projeto no NetBeans e execute a classe principal.

## Funcionalidades
- [x] Cadastro de clientes
- [ ] Cadastro de veículos
- [ ] Cadastro de serviços
- [ ] Ordens de serviço