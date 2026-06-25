**Note on Storage and Notifications:**
- We rely on both document IDs and timestamps to structure our storage. We designed it this way to ensure our caching mechanism works as efficiently as possible, allowing it to instantly recognize when a specific item has changed.
<br>
- To keep the notifications collection from exploding in size, we use a TTL index on the timestamp field to automatically delete outdated notifications.

    !!! warning
        However, we are currently facing a bug where the deployment of this TTL index remains stuck in a pending state for days, even after trying to reload it multiple times.