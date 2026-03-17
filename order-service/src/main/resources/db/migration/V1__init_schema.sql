-- Таблица заказов
CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        customer_id UUID NOT NULL,
                        total_amount NUMERIC(19, 4) NOT NULL, -- Используем NUMERIC для денег (Senior-стандарт)
                        status VARCHAR(50) NOT NULL,
                        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP, -- Всегда храним таймзону
                        updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Таблица Outbox событий
CREATE TABLE outbox_events (
                               id UUID PRIMARY KEY,
                               topic VARCHAR(255) NOT NULL,
                               payload TEXT NOT NULL,
                               created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ИНДЕКСЫ: Критически важны для Senior уровня
-- Индекс для фонового процесса Outbox (чтобы поиск новых записей был мгновенным)
CREATE INDEX idx_outbox_created_at ON outbox_events(created_at);

-- Индекс для поиска заказов конкретного пользователя
CREATE INDEX idx_orders_customer_id ON orders(customer_id);

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_orders_updated_at
    BEFORE UPDATE ON orders
    FOR EACH ROW
    EXECUTE PROCEDURE update_updated_at_column();