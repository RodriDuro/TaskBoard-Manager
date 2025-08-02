# 📋 TaskBoard Manager v2.0

> Sistema de gerenciamento de tarefas estilo Kanban desenvolvido em Java com interface Swing otimizada

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![Swing](https://img.shields.io/badge/GUI-Swing-green)
![Version](https://img.shields.io/badge/Version-2.0-brightgreen)
![License](https://img.shields.io/badge/License-MIT-yellow)

## 🎯 Visão Geral

O **TaskBoard Manager v2.0** é uma aplicação desktop robusta desenvolvida em Java que oferece um sistema completo de gerenciamento de tarefas no estilo Kanban. Inspirado no Trello, permite criar múltiplos boards personalizáveis, gerenciar cards através de colunas organizadas e monitorar o progresso com sistema de logs otimizado.

### ✨ Principais Funcionalidades

- 🗂️ **Múltiplos Boards**: Crie e gerencie vários boards simultaneamente
- 📋 **Sistema Kanban Completo**: Interface visual com colunas personalizáveis
- 🔄 **Fluxo de Trabalho Controlado**: Movimentação sequencial entre colunas
- 🚫 **Sistema de Bloqueio Avançado**: Bloqueie/desbloqueie cards com justificativas via interface
- 📊 **Sistema de Logs Otimizado**: Logs essenciais para produção
- 💾 **Persistência MySQL**: Dados seguros em banco robusto


## 🆕 Novidades da Versão 2.0

### 🔒 **Sistema de Bloqueio Melhorado**
- Indicadores visuais claros para cards bloqueados
- Tooltips informativos com motivos de bloqueio
- Prevenção de movimentação de cards bloqueados
- Interface contextual para bloqueio/desbloqueio

### 📊 **Logs Otimizados**
- Redução de logs verbosos (~37% menos entradas)
- Foco em informações essenciais (erros e warnings críticos)
- Melhor performance e clareza no debugging


## 🚀 Tecnologias e Arquitetura

### Stack Tecnológico
- **Java 17+** - Linguagem principal com recursos modernos
- **Swing** - Interface gráfica nativa otimizada  
- **MySQL 8.0** - Banco de dados robusto e confiável
- **JDBC** - Conectividade otimizada com banco

### Arquitetura
- **MVC Pattern** - Separação clara de responsabilidades
- **DAO Pattern** - Camada de acesso a dados isolada
- **Service Layer** - Lógica de negócio centralizada
- **Singleton Logger** - Sistema de logs unificado e otimizado

## 📁 Estrutura do Projeto

```
TaskBoardManager/
├── 📁 src/main/           # Código fonte principal
│   ├── 📁 dao/           # Data Access Objects
│   ├── 📁 model/         # Entidades do domínio
│   ├── 📁 service/       # Lógica de negócio
│   ├── 📁 view/          # Interface gráfica otimizada
│   ├── 📁 util/          # Logger (otimizado para produção)
│   └── Main.java         # Ponto de entrada v2.0
├── 📁 lib/               # Dependências (MySQL Connector)
├── 📁 bin/               # Classes compiladas
├── 📁 database/          # Banco de dados
│   ├── 📁 scripts/       # Scripts SQL e PowerShell
│   ├── README.md         # Documentação do banco
│   └── config.properties # Configurações
├── 📁 logs/              # Sistema de logs centralizado
├── 📁 docs/              # Documentação adicional
└── 📄 README.md          # Documentação completa v2.0
```

## ⚙️ Configuração e Instalação

### Pré-requisitos

- ☕ **Java 17 ou superior**
- 🗄️ **MySQL Server 8.0+**
- 🖥️ **Sistema operacional**: Windows, Linux ou macOS

### 🔧 Configuração do Banco de Dados

1. **Instale e configure o MySQL Server**
2. **Execute o script de criação automática:**
   ```sql
   -- O sistema cria automaticamente o banco e tabelas na primeira execução
   -- Ou execute manualmente: database/scripts/create_database.sql
   ```

3. **Configure as credenciais** (se necessário):
   ```java
   // src/main/dao/DatabaseConnection.java
   private static final String USER = "root";
   private static final String PASSWORD = "admin123";
   ```

### 🚀 Execução

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/seu-usuario/taskboard-manager.git
   cd taskboard-manager
   ```

2. **Compile o projeto:**
   ```bash
   javac -cp "lib/mysql-connector-j-8.0.33.jar;." -d bin src/main/**/*.java
   ```

3. **Execute a aplicação:**
   ```bash
   java -cp "lib/mysql-connector-j-8.0.33.jar;bin" main.Main
   ```


**Para começar a usar:**
1. Execute a aplicação
2. Clique em "📋 Criar Novo Board"
3. Digite o nome do seu projeto
4. Comece a criar seus cards!

## 📖 Guia de Uso

### 🎮 Menu Principal

O sistema inicia com um menu principal oferecendo:

- **📋 Criar Novo Board** - Cria um board personalizado
- **🎯 Selecionar Board** - Abre um board existente  
- **🗑️ Excluir Board** - Remove um board (com confirmação)
- **📊 Visualizar Logs** - Sistema de monitoramento em tempo real
- **🚪 Sair** - Encerra a aplicação

### 🗂️ Gerenciamento de Boards

#### Criação de Board
- Nome único obrigatório
- Colunas predefinidas: "A Fazer", "Em Progresso", "Concluído", "Cancelado"
- Validação automática de duplicatas

#### Tipos de Colunas
- **🟢 INICIAL** - Onde novos cards são criados (única)
- **🟡 PENDENTE** - Colunas de trabalho em progresso (múltiplas)
- **🔴 FINAL** - Tarefas concluídas (única)
- **⚫ CANCELADO** - Tarefas canceladas (única)

### 📋 Gerenciamento de Cards

#### Operações Disponíveis
- ➕ **Criar Card** - Título, descrição e coluna inicial
- ⬅️➡️ **Mover Card** - Entre colunas seguindo o fluxo
- 🚫 **Bloquear/Desbloquear** - Com justificativas obrigatórias via menu de contexto
- ❌ **Cancelar Card** - Move direto para coluna cancelado
- ✏️ **Editar Informações** - Atualizar dados do card

#### Regras de Movimentação
- Cards seguem ordem sequencial das colunas
- Bloqueios impedem movimentação


#### Sistema de Bloqueio
- **Bloquear Card**: Clique direito no card → "🚫 Bloquear Card" → Digite justificativa
- **Desbloquear Card**: Clique direito no card bloqueado → "🔓 Desbloquear Card" → Digite motivo
- **Indicação Visual**: Cards bloqueados aparecem com fundo vermelho
- **Restrições**: Cards bloqueados não podem ser movidos entre colunas

### 📊 Sistema de Logs e Monitoramento

O sistema implementa um **sistema de logs centralizado e otimizado**:

#### Recursos de Monitoramento
- 🖥️ **Interface Gráfica Integrada** - Visualização em tempo real
- 📋 **Acesso Direto** - Botão "📊 Visualizar Logs" no menu principal  
- ⚡ **Logs Otimizados** - Redução significativa na verbosidade
- 📁 **Arquivos Organizados** - Logs por data em `logs/taskboard_YYYYMMDD_HHMMSS.log`

#### Histórico e Auditoria
- 📊 **Tabela `card_history`** - Rastreamento completo de movimentações
- ⏰ **Timestamps Precisos** - Horário exato de cada operação
- 🔒 **Logs de Bloqueio** - Justificativas e razões de desbloqueio
- 📈 **Dados para Analytics** - Base para análises futuras

#### Tipos de Eventos Registrados
- ✅ **Criação de boards e cards**
- 🔄 **Movimentações entre colunas** 
- 🚫 **Bloqueios e desbloqueios**
- ❌ **Cancelamentos e exclusões**
- 🔌 **Conexões de banco de dados**
- ⚠️ **Erros e exceções**

## 🏗️ Arquitetura

### 🎨 Padrões de Design
- **MVC** - Separação clara de responsabilidades
- **DAO Pattern** - Abstração do acesso a dados
- **Service Layer** - Lógica de negócio centralizada
- **Singleton** - Logger centralizado

### 🗄️ Modelo de Dados

```sql
boards (id, name, creation_date)
    ↓
columns (id, name, order_position, type, board_id)
    ↓
cards (id, title, description, creation_date, is_blocked, column_id)
    ↓
card_history (id, card_id, from_column_id, to_column_id, action, timestamp, details)
```

## 🛠️ Utilitários e Ferramentas

### 🗄️ Scripts de Banco de Dados
- `database/scripts/create_database.sql` - Criação completa do schema
- `database/config.properties` - Configurações centralizadas

### 📋 Scripts de Build
- `build.bat` - Compilação e execução automática (Windows)
- `run.bat` - Execução direta (Windows)
- Estrutura compatível com Maven/Gradle

## 🔧 Manutenção e Monitoramento

### 📊 Sistema de Logs Otimizado
- 📁 **Localização**: `logs/taskboard_YYYYMMDD_HHMMSS.log`
- 🎯 **Foco**: Apenas erros críticos e warnings importantes
- 📊 **Produção**: Logs otimizados para ambiente de produção
- 🖥️ **Visualização**: Interface gráfica integrada no menu principal

### 💾 Backup e Recuperação
```sql
-- Backup manual
mysqldump -u root -p taskboard > backup_$(date +%Y%m%d).sql

-- Restauração
mysql -u root -p taskboard < backup_YYYYMMDD.sql
```

### 🔍 Diagnóstico Rápido
```bash
# Contar registros
mysql -u root -p -e "SELECT 
  (SELECT COUNT(*) FROM taskboard.boards) as boards,
  (SELECT COUNT(*) FROM taskboard.cards) as cards,
  (SELECT COUNT(*) FROM taskboard.card_history) as history;"
```

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 🎉 Changelog v2.0

### ✨ **Novos Recursos**
- Sistema de tooltips informativos com HTML responsivo

### 🔧 **Melhorias**
- Logs otimizados (~37% redução) focando em informações essenciais
- Renderização de cards melhorada com indicadores visuais de bloqueio
- Remoção de botões de exemplo/demonstração
- Performance melhorada na interface

### 🐛 **Correções**
- Problemas de compilação em utilitários
- Logs verbosos desnecessários
- Layout com espaços vazios excessivos

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

## 📞 Contato

- 👨‍💻 **Desenvolvedor**: Rodrigo Duro
- 📧 **Email**: 00718rj@gmail.com
- 🔗 **LinkedIn**: rbenevides

---

⭐ **TaskBoard Manager v2.0**
