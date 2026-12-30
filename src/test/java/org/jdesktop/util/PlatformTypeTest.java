package org.jdesktop.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
public class PlatformTypeTest
{
    private Field activePlatformType;
    private Object originalPlatform;
    private String originalOsName;

    @BeforeEach
    public void setUp() throws Exception
    {
        activePlatformType = PlatformType.class.getDeclaredField( "activePlatformType" );
        activePlatformType.setAccessible( true );
        originalPlatform = activePlatformType.get( null );
        originalOsName = System.getProperty( "os.name" );
        activePlatformType.set( null, null );
    }

    @AfterEach
    public void tearDown() throws Exception
    {
        if ( originalOsName == null )
            System.clearProperty( "os.name" );
        else
            System.setProperty( "os.name", originalOsName );
        activePlatformType.set( null, originalPlatform );
    }

    @Test
    public void detectsPlatforms() throws Exception
    {
        assertPlatform( "Windows 11", PlatformType.WINDOWS );
        assertPlatform( "LINUX", PlatformType.LINUX );
        assertPlatform( "Mac OS X", PlatformType.OS_X );
        assertPlatform( "FreeBSD", PlatformType.FREE_BSD );
        assertPlatform( "Unknown OS", PlatformType.DEFAULT );
        assertPlatform( null, PlatformType.DEFAULT );
    }

    @Test
    public void cachesDetectedPlatform()
    {
        System.setProperty( "os.name", "Linux" );
        assertEquals( PlatformType.LINUX, PlatformType.getPlatform() );

        System.setProperty( "os.name", "Windows 11" );
        assertEquals( PlatformType.LINUX, PlatformType.getPlatform() );
    }

    private void assertPlatform( String osName, PlatformType expected ) throws Exception
    {
        activePlatformType.set( null, null );
        if ( osName == null )
            System.clearProperty( "os.name" );
        else
            System.setProperty( "os.name", osName );

        assertEquals( expected, PlatformType.getPlatform(), osName );
    }
}
