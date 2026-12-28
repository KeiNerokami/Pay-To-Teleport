# PayTp command payment flow

```mermaid
flowchart TD
    Command[Paid command] --> Credits{Enough free credits?}
    Credits -->|Yes| ConsumeCredits[Consume credits]
    Credits -->|No| Count[Count remaining currency]
    Count --> Storage[Inventory plus enabled Ender Chest storage]
    Storage --> Enough{Enough currency?}
    Enough -->|No| Failure[Send currency-unavailable message]
    Enough -->|Yes| Deduct[Remove currency]
    ConsumeCredits --> Execute[Execute command]
    Deduct --> Execute
```

Requests charge the sender when `tpa` or `tpahere` is issued. The later acceptance is free and does not charge a second time. Warp and warp-back travel use the free path.
