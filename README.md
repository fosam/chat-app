# ChatApp — Multi‑Client Chat (Java, Swing, Sockets)

A clean, resume‑ready desktop chat application built with **Java 17**, **Swing**, **Sockets**, **Threads**, and **Maven**.  
It includes a multi‑threaded server and a user‑friendly client UI. Run multiple clients to chat in real time.

---

## ✨ Features
- **Multi‑threaded server**: one handler thread per client, thread‑safe broadcast registry
- **Desktop client (Swing)**: username prompt, server IP prompt, text area + input + Send button, Enter‑to‑send
- **Real‑time broadcast** to all connected clients
- **Simple build & run** with Maven; fat JAR for easy distribution
- Optional: **Windows installer** via `jpackage`

---

## 🧱 Architecture
```
+-----------+         +------------------+
| Client A  | <-----> |                  |
+-----------+         |                  |
                      |   Chat Server    |  accepts N sockets,
+-----------+         |   (port 12345)   |  spins handler thread
| Client B  | <-----> |                  |  per client, broadcasts
+-----------+         +------------------+  to others
```

- **Server** (TCP, port `12345`): accepts sockets, spins `ClientHandler` threads, broadcasts received lines to all clients.
- **Client**: connects to server, reader thread appends messages to UI on the Swing **Event Dispatch Thread** (EDT).

---

## ✅ Prerequisites
- **JDK 17+** (`java -version`)
- **Maven** (`mvn -v`)

> Windows quick install (PowerShell **Admin**):  
> - Install Chocolatey:  
>   ```powershell
>   Set-ExecutionPolicy Bypass -Scope Process -Force; `
>   [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; `
>   iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
>   ```
> - Install tools:  
>   ```powershell
>   choco install -y temurin17 maven
>   ```

---

## 📦 Project Structure
```
chat-app/
├─ pom.xml
└─ src/
   └─ main/
      ├─ java/
      │  └─ com/example/chat/
      │     ├─ ChatServer.java
      │     └─ ChatClientUI.java
      └─ resources/
```

Make sure both Java files start with:
```java
package com.example.chat;
```

---

## 🚀 Quick Start

### 1) Start the server
**Option A (exec plugin)** — PowerShell (quote the `-D` property!)
```powershell
mvn -q exec:java "-Dexec.mainClass=com.example.chat.ChatServer"
```

**Option B (compile then `java -cp`)**
```powershell
mvn -q compile
java -cp target\classes com.example.chat.ChatServer
```

### 2) Run the client (fat JAR)
Build once:
```powershell
mvn clean package
```
Run:
```powershell
java -jar target\chat-app-1.0.0-shaded.jar
```
- Enter a **username**.
- Leave **Server IP** as `localhost` if server runs on the same PC.
- Launch the JAR again to open more client windows.

> **Why server is not the default JAR main?**  
> The shaded JAR’s `Main-Class` is set to `ChatClientUI` (user-facing app).  
> Start the server via Option A/B above (or see *Advanced* to make a separate server JAR).

---

## 🧰 Alternate (Linux/macOS) commands
```bash
# Server (exec plugin)
mvn -q exec:java -Dexec.mainClass=com.example.chat.ChatServer

# Or compile + run
mvn -q compile
java -cp target/classes com.example.chat.ChatServer

# Client
mvn clean package
java -jar target/chat-app-1.0.0-shaded.jar
```

---

## 🏗️ Build & Distribute

### Fat JAR (client)
```powershell
mvn clean package
# -> target\chat-app-1.0.0-shaded.jar
```

### Windows installer (optional)
Requires JDK 17+ with `jpackage` on PATH.
```powershell
jpackage `
  --type exe `
  --name ChatApp `
  --app-version 1.0.0 `
  --input target `
  --main-jar chat-app-1.0.0-shaded.jar `
  --dest dist
```
Creates `dist\ChatApp-1.0.0.exe` (double‑click to install).

---

## ⚙️ Configuration
- **Port**: default is `12345`. To change it, update the constant in **both** files:
  - `ChatServer.java` → `private static final int PORT = 12345;`
  - `ChatClientUI.java` → `private static final int PORT = 12345;`
- **Firewall**: allow Java to listen on/communicate over the chosen port when prompted.

---

## 🧪 Troubleshooting

**`Unknown lifecycle phase ".mainClass=..."`**  
PowerShell parsed the property. Use either:
```powershell
mvn exec:java "-Dexec.mainClass=com.example.chat.ChatServer"
```
or
```powershell
mvn compile
java -cp target\classes com.example.chat.ChatServer
```

**`mvn : The term 'mvn' is not recognized`**  
Install Maven and reopen PowerShell. On Windows, Chocolatey works well:
```powershell
choco install -y maven
```

**Client cannot connect / `Connection refused`**  
- Ensure the **server is running** first.
- If client and server are on different PCs, use server’s LAN IP (e.g., `192.168.x.x`).
- Check firewall rules for port `12345`.

**No GUI appears**  
Run the client on a machine with a desktop environment (not headless SSH).

---

## 🧭 Roadmap (nice resume boosters)
- User login + presence (online/offline)
- Chat rooms / channels
- Message timestamps and formatting
- Persist history (SQLite)
- File sharing (send files over sockets)
- TLS/SSL sockets (secure chat)

---

## 🧾 License
MIT License — feel free to use, modify, and share.

---

## 🙌 Credits
Built for learning and showcasing **Advanced Java**: sockets, concurrency, and desktop UI.
