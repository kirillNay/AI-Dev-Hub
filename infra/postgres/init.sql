-- AI Dev Hub v1.1 Database Schema
-- Memory-First Architecture
-- Created: 2026-04-29

-- Extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Enums
CREATE TYPE config_type AS ENUM (
    'system_prompt',
    'custom_instruction',
    'tool_definition',
    'template',
    'skill'
);

CREATE TYPE config_scope AS ENUM (
    'global',
    'role',
    'template'
);

-- Projects Table
-- Memory-first: NO source code storage, only memory aggregation config
CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL UNIQUE,
    litellm_project_key VARCHAR(500) NOT NULL UNIQUE,
    aggregation_model VARCHAR(100) DEFAULT 'qwen3:30b',
    memory_base_path VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_projects_name ON projects(name);
CREATE INDEX idx_projects_litellm_key ON projects(litellm_project_key);

COMMENT ON TABLE projects IS 'Projects - memory aggregation configuration only, NO source code';
COMMENT ON COLUMN projects.litellm_project_key IS 'Virtual key from LiteLLM (sk-proj-{name}-{token})';
COMMENT ON COLUMN projects.aggregation_model IS 'Ollama model for memory aggregation (default: qwen3:30b)';
COMMENT ON COLUMN projects.memory_base_path IS 'Base path for markdown memory files';

-- Project Configs Table
-- Stores: roles, skills, templates, system prompts, custom instructions
CREATE TABLE project_configs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    type config_type NOT NULL,
    scope config_scope NOT NULL,
    name VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(project_id, type, scope, name)
);

CREATE INDEX idx_configs_project ON project_configs(project_id);
CREATE INDEX idx_configs_type ON project_configs(type);
CREATE INDEX idx_configs_scope ON project_configs(scope);
CREATE INDEX idx_configs_metadata ON project_configs USING GIN(metadata);

COMMENT ON TABLE project_configs IS 'All types of project configuration: roles, skills, templates, prompts';
COMMENT ON COLUMN project_configs.type IS 'Config type: system_prompt, custom_instruction, tool_definition, template, skill';
COMMENT ON COLUMN project_configs.scope IS 'Scope: global (all), role (specific role), template (specific template)';

-- Agent Events Table
-- Stores conversation events for memory aggregation
CREATE TABLE agent_events (
    id BIGSERIAL PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    user_message TEXT,
    assistant_message TEXT,
    model VARCHAR(100),
    metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMP DEFAULT NOW(),
    processed_at TIMESTAMP
);

CREATE INDEX idx_events_project ON agent_events(project_id);
CREATE INDEX idx_events_created ON agent_events(created_at);
CREATE INDEX idx_events_processed ON agent_events(processed_at) WHERE processed_at IS NULL;
CREATE INDEX idx_events_unprocessed ON agent_events(project_id, created_at) WHERE processed_at IS NULL;

COMMENT ON TABLE agent_events IS 'Conversation events captured from LiteLLM callback for memory aggregation';
COMMENT ON COLUMN agent_events.processed_at IS 'Timestamp when event was aggregated into memory (NULL = pending)';

-- Memory Aggregations Table
-- Results of LLM-driven memory aggregation with dynamic structure
CREATE TABLE memory_aggregations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    suggested_structure JSONB NOT NULL,
    applied_files TEXT[],
    aggregation_model VARCHAR(100) NOT NULL,
    event_count INT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_aggregations_project ON memory_aggregations(project_id);
CREATE INDEX idx_aggregations_created ON memory_aggregations(created_at DESC);
CREATE INDEX idx_aggregations_structure ON memory_aggregations USING GIN(suggested_structure);

COMMENT ON TABLE memory_aggregations IS 'Results of memory aggregation with dynamic structure suggested by LLM';
COMMENT ON COLUMN memory_aggregations.suggested_structure IS 'JSON with dynamic file paths suggested by LLM (NOT fixed categories)';
COMMENT ON COLUMN memory_aggregations.applied_files IS 'Array of file paths that were created/updated';

-- Triggers
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER projects_updated_at
    BEFORE UPDATE ON projects
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();

CREATE TRIGGER configs_updated_at
    BEFORE UPDATE ON project_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();

-- Sample data (for testing)
-- Uncomment to insert test project

-- INSERT INTO projects (name, litellm_project_key, memory_base_path)
-- VALUES (
--     'test-project',
--     'sk-proj-test-12345678',
--     '/tmp/ai-dev-hub-memory/test-project'
-- );

-- INSERT INTO project_configs (project_id, type, scope, name, content)
-- VALUES (
--     (SELECT id FROM projects WHERE name = 'test-project'),
--     'system_prompt',
--     'global',
--     'default',
--     'You are a helpful AI assistant. Focus on being clear and concise.'
-- );
