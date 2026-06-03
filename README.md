# RestaurantKitchen

A simple Java demonstration of a restaurant kitchen workflow using object-oriented concepts.

## Overview

This project models a restaurant kitchen where:

- `MenuItem` represents a dish with a name, identifier, price, and dietary category.
- `CustomerTicket` represents an order ticket for a table and its ordered menu items.
- `KitchenExpediter` manages active orders and allows chefs to claim tickets.
- `ChefTask` simulates a chef thread attempting to claim and process a ticket.
- `TicketAnalyzer` provides utility methods for analyzing ticket data.
- `LedgerManager` exports daily ticket totals to a ledger file.

## Key Features

- Ticket creation and validation
- Order tracking using `KitchenExpediter`
- Thread-safe ticket claiming by chefs
- Filtering high-value orders
- Counting menu items by dietary category
- Exporting ticket totals to a ledger file

## How to Run

From the `RestaurantKitchen` directory, compile and run the main Java class:

```bash
javac RestaurantKitchen.java
java RestaurantKitchen.RestaurantKitchen
```

## Example Behavior

The `main` method creates two tickets and registers them with the expediter. It then starts multiple chef threads trying to claim tickets.

Expected console output includes messages indicating whether each chef successfully claimed a ticket or if the ticket is already being handled.

## Notes

- `MenuItem` validates that dish names are not blank and prices are non-negative.
- `KitchenExpediter.claimTicket(...)` is synchronized to make ticket claiming thread-safe.
- `LedgerManager.exportDailyLedger(...)` writes ticket totals to a file and throws a custom `LedgerWriteException` on failure.

## Project Structure

- `RestaurantKitchen.java` - contains all classes and the `main` method for this demo.

## Extension Ideas

- Add support for multiple ticket statuses (e.g. `Pending`, `In Progress`, `Completed`).
- Track which chef claimed each ticket.
- Add menu item quantities to `CustomerTicket`.
- Improve the `main` demo to use dynamic ticket creation and real menu data.
