package sujan.mcp.server.guice;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.Test;
import sujan.mcp.core.pagination.PageTokenCodec;

import static org.junit.jupiter.api.Assertions.*;

class PaginationModuleTest {

    @Test
    void providesPageTokenCodec() {
        Injector injector = Guice.createInjector(new PaginationModule());

        PageTokenCodec codec = injector.getInstance(PageTokenCodec.class);

        assertNotNull(codec);
    }

    @Test
    void pageTokenCodecIsSingleton() {
        Injector injector = Guice.createInjector(new PaginationModule());

        PageTokenCodec first = injector.getInstance(PageTokenCodec.class);
        PageTokenCodec second = injector.getInstance(PageTokenCodec.class);

        assertSame(first, second);
    }
}
