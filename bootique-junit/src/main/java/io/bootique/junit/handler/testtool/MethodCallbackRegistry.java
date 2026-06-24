/*
 * Licensed to ObjectStyle LLC under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ObjectStyle LLC licenses
 * this file to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package io.bootique.junit.handler.testtool;

import io.bootique.junit.BQTestScope;
import io.bootique.junit.BQTestTool;
import io.bootique.junit.handler.HandlerUtil;
import io.bootique.junit.scope.BQAfterMethodCallback;
import io.bootique.junit.scope.BQAfterScopeCallback;
import io.bootique.junit.scope.BQBeforeMethodCallback;
import io.bootique.junit.scope.BQBeforeScopeCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.function.Predicate;

/**
 * @since 2.0
 */
public class MethodCallbackRegistry extends CallbackRegistry {

    public static MethodCallbackRegistry create(ExtensionContext context) {

        MethodCallbackRegistry registry = new MethodCallbackRegistry();

        Class<?> testType = context.getRequiredTestClass();
        Object testInstance = context.getRequiredTestInstance();
        Predicate<Field> predicate = f -> registry.supportedCallback(f);

        ReflectionUtils
                .findFields(testType, predicate, ReflectionUtils.HierarchyTraversalMode.TOP_DOWN)
                .forEach(f -> registry.add(HandlerUtil.resolveInstance(testInstance, f)));

        return registry;
    }

    @Override
    public boolean supportedCallback(Field callbackField) {
        BQTestTool a = callbackField.getAnnotation(BQTestTool.class);
        if (a == null) {
            return false;
        }

        return switch (a.value()) {
            case TEST_METHOD -> true;
            case IMPLIED -> !ReflectionUtils.isStatic(callbackField);
            default -> false;
        };
    }

    protected void add(Object callback) {
        if (callback instanceof BQBeforeScopeCallback scopeCallback) {
            this.beforeEach = addToCallbacks(beforeEach, c -> scopeCallback.beforeScope(BQTestScope.TEST_METHOD, c));
        }

        if (callback instanceof BQBeforeMethodCallback methodCallback) {
            this.beforeEach = addToCallbacks(beforeEach, c -> methodCallback.beforeMethod(BQTestScope.TEST_METHOD, c));
        }

        if (callback instanceof BQAfterMethodCallback methodCallback1) {
            this.afterEach = addToCallbacks(afterEach, c -> methodCallback1.afterMethod(BQTestScope.TEST_METHOD, c));
        }

        if (callback instanceof BQAfterScopeCallback scopeCallback1) {
            this.afterEach = addToCallbacks(afterEach, c -> scopeCallback1.afterScope(BQTestScope.TEST_METHOD, c));
        }
    }
}
