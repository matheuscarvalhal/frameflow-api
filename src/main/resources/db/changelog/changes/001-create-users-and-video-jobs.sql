--liquibase formatted sql

--changeset frameflow:001-create-users
CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

--changeset frameflow:002-create-video-jobs
CREATE TABLE video_jobs (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    original_filename VARCHAR(255) NOT NULL,
    input_path VARCHAR(500) NOT NULL,
    output_path VARCHAR(500),
    status VARCHAR(32) NOT NULL,
    frame_count INTEGER,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

--changeset frameflow:003-create-video-jobs-indexes
CREATE INDEX idx_video_jobs_user_created_at ON video_jobs(user_id, created_at DESC);
CREATE INDEX idx_video_jobs_status ON video_jobs(status);