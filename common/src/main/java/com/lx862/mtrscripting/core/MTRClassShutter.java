package com.lx862.mtrscripting.core;

import com.lx862.mtrscripting.api.ClassRule;
import vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.ClassShutter;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;

import java.util.Arrays;

/**
 * By default, MTR Scripting does not allow loading any arbitrary java class for security reasons<br>
 * Here, you can explicitly allow a class to be loaded.<br>
 * It is compared using String.startWith, so this can also be used for allowing a whole package (e.g. java.awt)<br>
 * Please use this wisely instead of blindly allowing classes for your convenience, we don't want a script to affect anything outside of MC.
 *
 * <p>Allow rules are broad (whole packages), so the deny rules below have to explicitly carve out the
 * classes inside those packages that would otherwise let a script escape: process spawning, class
 * loading / reflection, thread creation, file system access and network access. Deny rules always win,
 * so add a deny rule rather than narrowing an allow rule that scripts already depend on.</p>
 */
public class MTRClassShutter implements ClassShutter {
    private final ObjectList<ClassRule> allowedScriptClasses = new ObjectArrayList<>();
    private final ObjectList<ClassRule> deniedScriptClasses = new ObjectArrayList<>();

    public MTRClassShutter() {
        // Default
        allowClass(
            ClassRule.parse("net.minecraft.*"),
            ClassRule.parse("java.awt.*"),
            ClassRule.parse("java.time.*"),
            ClassRule.parse("java.lang.*"),
            ClassRule.parse("java.math.*"),
            ClassRule.parse("java.util.*"),
            ClassRule.parse("javax.imageio.*"),
            ClassRule.parse("sun.java2d.*"),
            ClassRule.parse("sun.font.*"),
            ClassRule.parse("java.io.Closeable"),
            ClassRule.parse("java.io.InputStream"),
            ClassRule.parse("java.io.OutputStream")
        );
        denyClass(
                // Reflection and dynamic class loading
                ClassRule.parse("java.lang.reflect.*"),
                ClassRule.parse("java.lang.invoke.*"),
                ClassRule.parse("java.lang.Class.*"),
                ClassRule.parse("java.lang.ClassLoader.*"),
                ClassRule.parse("java.lang.foreign.*"),
                ClassRule.parse("jdk.internal.*"),
                ClassRule.parse("jdk.*"),

                // Process spawning, threads and JVM shutdown
                ClassRule.parse("java.lang.System.*"),
                ClassRule.parse("java.lang.Runtime.*"),
                ClassRule.parse("java.lang.Process.*"),
                ClassRule.parse("java.lang.Thread.*"),
                ClassRule.parse("java.lang.SecurityManager.*"),
                ClassRule.parse("java.lang.Compiler.*"),
                ClassRule.parse("java.lang.Shutdown.*"),
                ClassRule.parse("java.lang.Module.*"),

                // File system access
                ClassRule.parse("java.io.File"),

                // Background work and logging (both can write files or run forever)
                ClassRule.parse("java.util.concurrent.*"),
                ClassRule.parse("java.util.Timer.*"),
                ClassRule.parse("java.util.logging.*"),
                ClassRule.parse("java.util.prefs.*"),

                // Scripting engines and naming/dependency lookups
                ClassRule.parse("javax.script.*"),
                ClassRule.parse("javax.naming.*"),
                ClassRule.parse("javax.tools.*"),
                ClassRule.parse("javax.net.*"),
                ClassRule.parse("javax.management.*"),
                ClassRule.parse("java.util.ServiceLoader"),

                // Desktop integration
                ClassRule.parse("java.awt.Toolkit"),
                ClassRule.parse("java.awt.Desktop"),
                ClassRule.parse("java.awt.Robot"),
                ClassRule.parse("java.awt.datatransfer.*"),

                // The Rhino runtime itself can be used to remove the class shutter again
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.Context.*"),
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.ContextFactory.*"),
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.ScriptRuntime.*"),
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.WrapFactory.*"),
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.ClassShutter.*"),
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.NativeJavaPackage.*"),
                ClassRule.parse("vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.ImporterTopLevel.*")
        );
    }

    /**
     * By default, MTR Scripting does not allow loading any arbitrary java class for security reasons
     * Here, you can explicitly allow a class to be loaded.
     * It is compared using String.startWith, so this can also be used for allowing a whole package (e.g. java.awt)
     * Please use this wisely instead of blindly allowing classes for your convenience, we don't want a script to affect anything outside of MC.
     */
    public void allowClass(ClassRule... classRules) {
        allowedScriptClasses.addAll(Arrays.asList(classRules));
    }

    public void denyClass(ClassRule... classRules) {
        deniedScriptClasses.addAll(Arrays.asList(classRules));
    }

    @Override
    public boolean visibleToScripts(String fullClassName) {
        // Deny rules come first: the prefixes below are allowed unconditionally, so a deny rule would
        // otherwise never be able to take a class back out of one of those packages.
        if (isClassDenied(fullClassName)) return false;
        return fullClassName.startsWith("com.lx862.mtrscripting.util") || fullClassName.startsWith("cn.zbx1425.sowcer.math") || isClassAllowed(fullClassName);
    }

    private boolean isClassDenied(String str) {
        for(ClassRule cs : deniedScriptClasses) {
            if(cs.match(str)) return true;
        }
        return false;
    }

    private boolean isClassAllowed(String str) {
        for(ClassRule cs : allowedScriptClasses) {
            if(cs.match(str)) return true;
        }
        return false;
    }
}
