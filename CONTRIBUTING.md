# Contributing

Thanks for considering a contribution to **Dress Collection Manager**! It began as a Programming Language II assignment at Southeast University, and improvements are welcome.

## Setup

Requires JDK 17+. Maven comes via the wrapper — no separate install needed.

```bash
git clone https://github.com/hasan2733/Dress-Collection-Java-FX-Assignment.git
cd Dress-Collection-Java-FX-Assignment
./mvnw test          # unit tests
./mvnw javafx:run    # run the app (file-only mode without DB_PASSWORD)
```

For MySQL mode, run `database/schema.sql` once and set `DB_URL` / `DB_USER` / `DB_PASSWORD` environment variables (see `.env.example`). **Never commit a real password.**

## Making changes

1. Fork the repository and create a branch: `git checkout -b fix/short-description`
2. Keep the two-scene assignment behaviour intact (validation rules, masked discount code, low-stock highlighting) unless the change is explicitly about improving it.
3. Keep FXML ids and controller handlers in sync — renaming one without the other breaks the scene at runtime.
4. Add or update tests in `src/test` when you touch parsing, validation or persistence logic.
5. Run `./mvnw test` before pushing.
6. Open a pull request with a clear title, what changed, and how you tested it. Screenshots help for UI changes.

## Good first contributions

- Implement the Edit flow (currently a "coming soon" dialog).
- Add sorting/filtering by price or stock level.
- Export the collection to CSV/PDF.
- Dark theme toggle in `app.css`.
