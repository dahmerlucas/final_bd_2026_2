# Salve davi

https://moodle.ufrgs.br/pluginfile.php/8710035/mod_resource/content/17/enunciado_FBD_2026.pdf
Link pro pdf do enunciado


## 3. Pré-requisitos e instalação

Você precisa de três coisas:

| Ferramenta | Versão mínima | Para quê                      |
|------------|---------------|-------------------------------|
| **JDK**    | 25+           | compilar e executar Java      |
| **Maven**  | 3.9+          | build, testes e relatório     |
| **Git**    | qualquer      | baixar o projeto (opcional)   |

> **JDK, não JRE.** Você precisa do *Development Kit* (que inclui o compilador `javac`).
> Qualquer distribuição serve (Temurin, OpenJDK, Oracle...). 

JUnit e JaCoCo **não precisam ser instalados manualmente**: o Maven os baixa
sozinho na primeira execução, a partir do `pom.xml` (precisa de internet nessa primeira vez).

### 3.1 macOS

Usando o [Homebrew](https://brew.sh):

```bash
brew install openjdk@25 maven git
```

Depois de instalar o JDK, o Homebrew mostra uma instrução para que o sistema o encontre.
Normalmente é:

```bash
sudo ln -sfn "$(brew --prefix openjdk@21)/libexec/openjdk.jdk" /Library/Java/JavaVirtualMachines/openjdk-25.jdk
```

### 3.2 Windows

Opção A — **winget** (PowerShell, Windows 10/11):

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Git.Git
```

O Maven não tem pacote oficial no winget. Instale-o manualmente:

1. Baixe o arquivo `apache-maven-3.9.x-bin.zip` em <https://maven.apache.org/download.cgi>.
2. Extraia em, por exemplo, `C:\Program Files\Maven\apache-maven-3.9.x`.
3. Adicione a pasta `bin` ao **PATH**:
   *Iniciar → "Editar as variáveis de ambiente do sistema" → Variáveis de Ambiente →
   `Path` → Novo →* `C:\Program Files\Maven\apache-maven-3.9.x\bin`.
4. Crie a variável `JAVA_HOME` apontando para a pasta do JDK
   (ex.: `C:\Program Files\Eclipse Adoptium\jdk-21.x.x-hotspot`).
5. **Feche e reabra** o terminal.

Opção B — instaladores gráficos: JDK em <https://adoptium.net>, Git em <https://git-scm.com>.

Alternativa mais simples: se você usar o **IntelliJ IDEA**, ele já traz um Maven embutido
(veja a [seção 9](#9-usando-uma-ide)).

### 3.3 Linux (Debian/Ubuntu)

```bash
sudo apt update
sudo apt install openjdk-21-jdk maven git
```

Em Fedora: `sudo dnf install java-21-openjdk-devel maven git`.

### 3.4 Verificando a instalação

Abra um **novo** terminal e execute:

```bash
java -version
javac -version
mvn -version
git --version
```

Todos devem imprimir uma versão. Exemplo esperado para o Maven:

```
Apache Maven 3.9.x
Maven home: ...
Java version: 25.x.x, vendor: ...
```

Se algum comando der "não encontrado", veja a [seção 12](#12-solução-de-problemas).

---

## 5. Compilando o projeto

```bash
mvn compile
```

Na primeira vez o Maven baixa vários arquivos (plugins e bibliotecas) — pode levar
alguns minutos. Nas próximas execuções é rápido.

Resultado esperado no final:

```
[INFO] BUILD SUCCESS
```

Os arquivos `.class` ficam em `target/classes/`.

---

## 6. Executando o programa
