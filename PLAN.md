# CCAR-F Mentorship Tracker

## Candidate
Gopaldas Sharma

## Goal
Pass CCAR-F (Claude Certified Architect - Foundations)

## Project
Engineering Intelligence Assistant

---

# Recovery Template

If chat context is lost:

CCAR-F Mentorship

Project:
Engineering Intelligence Assistant

Current Day: X

Completed Days:
1, 2, 3 ...

Current Progress:
[paste latest status]

Continue from curriculum.

---

# Final Project Architecture

Engineering Intelligence Assistant

├── Claude API
├── Prompt Engineering
├── Structured Outputs
├── Context Management
├── Tool Calling
├── MCP Server
├── Agent SDK
├── Multi-Agent Orchestration
├── Reliability Patterns
├── Claude Code
└── CI/CD Integration

---

# Phase 1 : Foundations (Days 1-5)

## Day 1 ✅ COMPLETE

Topics

- Claude API Fundamentals
- Messages API
- Authentication
- Model Selection
- Request Structure
- Response Structure
- Context Window Basics

Implementation

- Spring Boot Setup
- Claude API Integration
- /analyze Endpoint
- Response Parsing

Reading

- Messages API
- Context Windows
- API Reference

Key Exam Concepts

- Claude is stateless
- Application manages conversation history
- Conversation history becomes context
- Context consumes tokens
- Context rot occurs with excessive context

---

## Day 2

Topic

Prompt Engineering Fundamentals

Implementation

- AnalysisType Enum
- Prompt Templates
- Dynamic Prompts

Learn

- System Prompt
- User Prompt
- Assistant Message
- Prompt Structure
- Role Prompting

Exam Focus

- Prompt Engineering
- Instruction Design

---

## Day 3

Topic

Structured Outputs

Implementation

- SummaryResponse
- SecurityReviewResponse
- BugReviewResponse

Learn

- Structured Output
- JSON Responses
- Deterministic Results
- Validation Patterns

Exam Focus

- Structured Output Architecture

---

## Day 4

Topic

Context Engineering

Implementation

- Conversation Context
- History Management

Learn

- Context Window
- Token Usage
- Context Rot
- Compaction

Exam Focus

- Context Management

---

## Day 5

Topic

Prompt Caching

Implementation

- Shared Context
- Reusable Instructions

Learn

- Cost Optimization
- Latency Reduction
- Cache Strategy

Exam Focus

- Cost vs Performance

---

# Phase 2 : Tool Use (Days 6-10)

## Day 6

Topic

Tool Calling Fundamentals

Implementation

- SearchDesignDocTool

Learn

- Tool Definitions
- Tool Selection

Exam Focus

- Tool Usage

---

## Day 7

Topic

Multiple Tools

Implementation

- Design Tool
- Jira Tool
- Code Search Tool

Learn

- Tool Orchestration

Exam Focus

- Tool Coordination

---

## Day 8

Topic

Tool Error Handling

Implementation

- Failure Handling
- Retry Strategies

Learn

- Resilience Patterns

Exam Focus

- Reliability

---

## Day 9

Topic

Built-in Tools vs Custom Tools

Learn

- Tool Tradeoffs
- Tool Design Decisions

Exam Focus

- Architecture Decisions

---

## Day 10

Mini Project Review

Engineering Assistant v1

Review Areas

- Prompts
- Context
- Tools
- Architecture

---

# Phase 3 : MCP (Days 11-16)

## Day 11

Topic

MCP Fundamentals

Learn

- MCP Architecture
- MCP Server
- MCP Tools
- MCP Resources
- MCP Prompts

Exam Focus

- MCP Basics

---

## Day 12

Build

First MCP Server

Implementation

- Local MCP Server

---

## Day 13

Topic

Resources

Implementation

- Architecture Docs
- Knowledge Base
- Project Documents

Exam Focus

- Resource Design

---

## Day 14

Topic

MCP Tools

Implementation

- Search Tool
- Knowledge Retrieval Tool

Exam Focus

- Tool Design

---

## Day 15

Topic

MCP Design Patterns

Learn

- When MCP Should Be Used
- When MCP Should Not Be Used

Exam Focus

- Architecture Tradeoffs

---

## Day 16

MCP Review

Project Review

---

# Phase 4 : Agent SDK (Days 17-22)

## Day 17

Topic

Agent SDK Fundamentals

Learn

- Agent Loop
- Agent Lifecycle
- Delegation

Exam Focus

- Agent Architecture

---

## Day 18

Build

Architecture Review Agent

---

## Day 19

Build

Security Review Agent

---

## Day 20

Build

Testing Review Agent

---

## Day 21

Build

Coordinator Agent

Architecture

Coordinator Agent
├── Security Agent
├── Architecture Agent
└── Testing Agent

Exam Focus

- Multi-Agent Design

---

## Day 22

Agent SDK Review

Exam Focus

- Agent Orchestration

---

# Phase 5 : Reliability (Days 23-26)

## Day 23

Topic

Human In The Loop

Implementation

- Approval Workflow

Exam Focus

- Escalation Patterns

---

## Day 24

Topic

Retries and Fallbacks

Implementation

- Retry Logic
- Fallback Models

Exam Focus

- Reliability

---

## Day 25

Topic

Evaluation and Validation

Implementation

- Self Review
- Self Validation

Exam Focus

- Quality Assurance

---

## Day 26

Topic

Production Readiness

Learn

- Logging
- Monitoring
- Observability
- Recovery

Exam Focus

- Production AI Systems

---

# Phase 6 : Claude Code (Days 27-29)

## Day 27

Topic

Claude Code Fundamentals

Learn

- CLAUDE.md
- Plan Mode
- Workflow Management

Exam Focus

- Claude Code

---

## Day 28

Topic

Skills

Implementation

- Custom Skills

Exam Focus

- Skill Design

---

## Day 29

Topic

Claude Code + CI/CD

Implementation

- Pull Request Review
- Automation Pipeline

Exam Focus

- CI/CD Integration

---

# Phase 7 : Certification Readiness (Day 30)

## Day 30

Full Review

Topics

- Prompt Engineering
- Structured Output
- Context Management
- Tool Use
- MCP
- Agent SDK
- Reliability
- Claude Code

Activities

- Mock Exam
- Architecture Scenarios
- Weak Area Assessment
- Final Revision

---

# Current Progress

## Day 1 Status

COMPLETE

Topics Completed

✓ Claude API Fundamentals

✓ Messages API

✓ API Authentication

✓ Model Selection

✓ Request Structure

✓ Response Structure

✓ Context Window Basics

Implementation Completed

✓ Spring Boot Project

✓ Claude API Integration

✓ RestClient Configuration

✓ /analyze Endpoint

✓ Response DTO

✓ Claude Response Parsing

✓ Active Model Configuration

Current Working Package

package com.claude.Engineering.Iintelligence

Current Active Model

claude-sonnet-5-5

---

# Mentorship Rules

1. Focus only on current topic.
2. Build one project throughout the course.
3. Every topic extends previous implementation.
4. Theory → Architecture → Implementation → Exam Perspective.
5. Daily reading from Anthropic documentation.
6. Day ends with:
    - Summary
    - Reading material
    - Tracker update
7. If context is lost, use Recovery Template above.

---

# Recommended Anthropic Reading Order

1. Messages API
2. Context Windows
3. Prompt Engineering
4. Structured Outputs
5. Tool Use
6. MCP
7. Agent SDK
8. Reliability Patterns
9. Claude Code
10. CI/CD Workflows

---

Target Outcome

Pass CCAR-F and build a production-grade Engineering Intelligence Assistant demonstrating:

✓ Claude API
✓ Prompt Engineering
✓ Structured Output
✓ Tool Calling
✓ MCP
✓ Agent SDK
✓ Multi-Agent Systems
✓ Reliability Patterns
✓ Claude Code
✓ CI/CD Integration