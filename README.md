# Prontuário Único — MVP hospitalar

Um prontuário que passa por todos os setores: recepção → triagem → consultório → laboratório → farmácia e estoque → internação, e depois o app em casa para o paciente e a família.

| Pasta | O que é | Tecnologia |
|---|---|---|
| `backend/` | API e regras (alergias, estoque, atestado travado, auditoria) | Java 21 · Spring Boot 3 · JPA · PostgreSQL (H2 para testar) |
| `web/` | Site da equipe do hospital | React 18 · TypeScript · Vite |
| `mobile/` | App do paciente e da família | Expo · React Native · TypeScript |
| `prototipo/` | Primeira versão, só para apresentação | HTML |

## Como rodar

**1. Servidor**
```bash
cd backend
mvn spring-boot:run
```
Sobe em http://localhost:8080 com banco H2 em arquivo (`backend/dados/`). Para usar PostgreSQL, defina `DATABASE_URL`, `DB_USER` e `DB_PASSWORD`.

**2. Site**
```bash
cd web
npm install
npm run dev
```
Abra http://localhost:5173. No primeiro acesso, o site pede para criar o usuário master.

**3. App**
```bash
cd mobile
npm install
npx expo start
```
Leia o QR code com o Expo Go (Android ou iPhone) ou aperte `w` para abrir no navegador. No celular, toque em "Endereço do servidor" e coloque o IP do computador, por exemplo `http://192.168.0.10:8080`.

## Usuários de exemplo (senha 1234)

| Login | Setor |
|---|---|
| ana | Recepção |
| carla | Enfermagem / triagem |
| paulo | Médico |
| ricardo | Farmácia |
| diretoria | Gestão |
| maria | Paciente (app) |
| joao | Família da Maria (app) |

Para desligar os dados de exemplo: `DADOS_EXEMPLO=false`.

## Verificação automática

A cada envio, o GitHub compila o servidor e roda o teste do fluxo completo, gera o site e confere os tipos do app (`.github/workflows/ci.yml`).
