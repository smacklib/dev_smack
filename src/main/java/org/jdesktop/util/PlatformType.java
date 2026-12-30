/*
 * Smack Java @ https://github.com/smacklib/dev_smack
 *
 * Copyright © 2022-2026 Michael G. Binz
 */

package org.jdesktop.util;

import java.util.Map;
import java.util.Objects;

import org.smack.util.ReflectionUtil;
import org.smack.util.ResourceUtil;
import org.smack.util.StringUtil;

/**
 * @author Illya Yalovyy
 */
public enum PlatformType
{
    DEFAULT (
            "Default",
            StringUtil.EMPTY_STRING ),
    FREE_BSD (
            "FreeBSD",
            "bsd",
            "freebsd"),
    LINUX (
            "Linux",
            "lin",
            "linux"),
    OS_X (
            "Mac OS X",
            "mac",
            "mac os x"),
    WINDOWS (
            "Windows",
            "win",
            "windows");

    /**
     * An end user compatible platform name.
     */
    public final String name;

    /**
     * A resource suffix.
     */
    public final String resourceSuffix;

    /**
     * Patterns matched against os.name to detect a platform type.
     */
    private final String[] patterns;

    private PlatformType(String name, String resourcePrefix, String... patterns) {
        this.name = name;
        this.resourceSuffix = resourcePrefix;
        this.patterns = patterns;
    }

    private String[] getPatterns() {
        return patterns;
    }

    /**
     * @param platformType A platform type.
     * @return True if the passed platform equals the current platform.
     */
    public static boolean is( PlatformType platformType )
    {
        return getPlatform() ==  Objects.requireNonNull( platformType );
    }

    @Override
    public String toString() {
        return name;
    }

    private static PlatformType activePlatformType;

    /**
     * @return The current platform.
     */
    public static PlatformType getPlatform()
    {
        if (activePlatformType != null)
            return activePlatformType;

        activePlatformType = PlatformType.DEFAULT;

        String osName = System.getProperty("os.name");

        if (osName != null) {
            osName = osName.toLowerCase();
            for (PlatformType platformType : PlatformType.values()) {
                for (String pattern : platformType.getPatterns()) {
                    if (osName.startsWith(pattern)) {
                        return activePlatformType = platformType;
                    }
                }
            }
        }

        return activePlatformType;
    }

    private static <T> T createDefaultInstance( Class<T> clazz )
    {
        try
        {
            return clazz.getDeclaredConstructor().newInstance();
        }
        catch ( Exception e )
        {
            throw new IllegalArgumentException( e );
        }
    }

    /**
     * Load a platform specific class.
     *
     * @param pClass The prototype class which may be of interface type.
     * This classes resources are read and the resource suffix key is
     * resolved against the class.  If the key is defined, then its
     * value must be a class name.  This gets loaded and an instance is
     * returned.
     * If the key is not defined, then it is tried to create an instance of
     * the passed class.
     * Design:  If no fallback exists, pass an interface and handle the
     * thrown exception as 'Platform not supported'. Otherwise pass a class
     * with a public constructor.
     *
     * @param <T> The result type.
     * @return An instance of the passed class or interface. Throws a runtime
     * exception if loading fails.
     */
    public static <T> T load( Class<T> pClass )
    {
        PlatformType platformType =
                getPlatform();

        if ( platformType == PlatformType.DEFAULT )
        {
            // If platform is default, the passed class must be
            // creatable.
            return createDefaultInstance( pClass );
        }

        Map<String, String> resrc =
                ResourceUtil.getClassResourceMap( pClass );

        String platformClassName =
                resrc.get( platformType.resourceSuffix );

        if ( StringUtil.isEmpty( platformClassName ) )
        {
            // If no name is defined we try to fall back
            // on an instance of the passed class.
            return createDefaultInstance( pClass );

        }

        try
        {
            @SuppressWarnings("unchecked")
            Class<T> resultClass =
                (Class<T>)pClass.getClassLoader().loadClass( platformClassName );

            return ReflectionUtil.createInstanceX( resultClass );
        }
        catch ( Exception e )
        {
            throw new RuntimeException( ReflectionUtil.unwrap( e ) );
        }
    }
}
