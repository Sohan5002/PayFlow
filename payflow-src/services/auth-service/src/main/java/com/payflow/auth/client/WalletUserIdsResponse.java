package com.payflow.auth.client;

import java.util.List;

public record WalletUserIdsResponse(
        List<String> userIds,
        String nextCursor,
        boolean hasMore
) {
}