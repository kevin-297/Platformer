package com.platformer.core.entity;

public record MovementStats(double maxHSpeed, double maxFallSpeed,
                            double hAcceleration, double turnAcceleration,
                            double jumpSpeed, double friction,
                            double actionDelay) {}