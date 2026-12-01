# TechLab Inventory & Service Desk

Projeto prático de Programação Orientada a Objetos e Persistência.

## Escopo

Sistema para gestão de ativos de TI (servidores, estações de trabalho e dispositivos de rede) e chamados de suporte técnico.

## Linguagem e ferramentas

- Linguagem: Java
- Controle de versão: Git e GitHub
- Persistência: arquivos locais (.csv), evoluindo para banco relacional

## Arquitetura (camadas)

- `model` — classes de domínio: `AtivoTI` (abstrata), `Servidor`, `EstacaoTrabalho`, `DispositivoRede`, `ChamadoSuporte`
- `interfaces` — contratos: `IConexaoBD`, `INotificavel`, `IPersistencia`
- `exception` — exceções personalizadas: `EquipamentoNaoEncontradoException`, `FalhaConexaoBDException`
- `repository` — `AtivoRepository` e `ChamadoRepository` com operações CRUD
- `service` — regras de negócio e notificações
- `main` — ponto de entrada da aplicação

## Como executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/SamAlexy/TechLabPOO.git
   cd TechLabPOO
   ```

2. Compile e execute (após o JDK 17 estar instalado):

   ```bash
   javac -d out $(find src -name "*.java")
   java -cp out main.Main
   ```

## Entrega final

- Histórico de commits ao longo das aulas
- Release `v1.0-final` com a versão consolidada
