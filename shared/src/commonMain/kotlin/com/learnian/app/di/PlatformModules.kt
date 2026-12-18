package com.learnian.app.di

import org.koin.core.module.Module

/** Platform bindings the app graph cannot declare in common code. */
expect val platformModules: List<Module>