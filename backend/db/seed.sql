-- Sample seed data for Task Manager
INSERT INTO tasks (title, description, status, priority, due_date) VALUES
  ('Design database schema and migrations', 'Define SQLite tables, constraints, and indexes for tasks with automatic migration runner.', 'done', 'high', date('now', '-2 days')),
  ('Build REST API endpoints with validation', 'Implement Express routes for listing, creating, updating, retrieving, and deleting tasks with Zod validation.', 'done', 'high', date('now', '-1 days')),
  ('Implement search and multi-filter bar', 'Add title search, status filter, priority filter, and sorting controls to the task list.', 'in_progress', 'high', date('now', '+1 days')),
  ('Add delete confirmation dialog', 'Prompt the user with an accessible confirmation modal before permanently deleting a task.', 'in_progress', 'medium', date('now', '+2 days')),
  ('Write API integration tests', 'Cover CRUD operations, validation errors, 404 responses, filtering, and pagination.', 'todo', 'high', date('now', '+3 days')),
  ('Verify responsive mobile layout', 'Test task list, filters, and modals on 375px mobile and 1280px desktop viewports.', 'todo', 'medium', date('now', '+4 days')),
  ('Set up Docker and Docker Compose', 'Create multi-stage Dockerfile and docker-compose.yml with persistent SQLite volume.', 'todo', 'medium', date('now', '+5 days')),
  ('Update README with setup instructions', 'Document prerequisites, environment variables, local dev commands, and API endpoints.', 'todo', 'low', date('now', '+6 days')),
  ('Review overdue task highlighting', 'Ensure tasks past their due date (and not done) show a clear overdue indicator.', 'todo', 'low', date('now', '-1 days'));
