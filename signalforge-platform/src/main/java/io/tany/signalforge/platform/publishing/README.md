# Publishing

## Publishing should only care about:

* What content to publish?
* Where to publish?
* Was publishing successful?

It should not know anything about agents, workflows, or approvals.

## High-Level Flow

Mission
    ↓
Workflow
    ↓
Approval
    ↓
Publishing

## Publishing Flow 

Mission
    ↓
Workflow Completed
    ↓
Approval Completed
    ↓
PublishingService.publish()
    ↓
GitHubPublisher
    ↓
PublishedContent Saved
    ↓
MissionStatus = PUBLISHED

## Publishing Flow With Conditions

PENDING
↓
PUBLISHING
↓
PUBLISHED

or

PENDING
↓
PUBLISHING
↓
FAILED

## Relationship between Mission and PublishedContent

Mission 1
    |
    | 1:N
    |
PublishedContent N

A single mission:

Mission
-------
missionId = M1
title = "Weekly Geopolitical Analysis"

can be published to multiple destinations:

PublishedContent
----------------
publishId = P1
missionId = M1
platform = GITHUB

PublishedContent
----------------
publishId = P2
missionId = M1
platform = MEDIUM

PublishedContent
----------------
publishId = P3
missionId = M1
platform = LINKEDIN
