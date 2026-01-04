package sujan.mcp.server.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import sujan.mcp.core.pagination.PageTokenCodec;

public class PaginationModule extends AbstractModule {

    @Provides
    @Singleton
    PageTokenCodec providePageTokenCodec() {
        return new PageTokenCodec();
    }
}
