-- Create auth schema
CREATE SCHEMA IF NOT EXISTS auth;

-- Create profiles table
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    username TEXT UNIQUE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create games table
CREATE TABLE IF NOT EXISTS public.games (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status TEXT NOT NULL CHECK (status IN ('waiting', 'playing', 'finished')),
    max_players INTEGER NOT NULL DEFAULT 4,
    current_turn INTEGER NOT NULL DEFAULT 0,
    deck JSONB NOT NULL DEFAULT '[]'::jsonb,
    discard_pile JSONB NOT NULL DEFAULT '[]'::jsonb,
    winner_id UUID REFERENCES public.profiles(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create game_players table
CREATE TABLE IF NOT EXISTS public.game_players (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id UUID NOT NULL REFERENCES public.games(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    player_order INTEGER NOT NULL,
    hand JSONB NOT NULL DEFAULT '[]'::jsonb,
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_protected BOOLEAN NOT NULL DEFAULT false,
    tokens INTEGER NOT NULL DEFAULT 0,
    discarded_cards JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(game_id, player_id),
    UNIQUE(game_id, player_order)
);

-- Create game_actions table
CREATE TABLE IF NOT EXISTS public.game_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    game_id UUID NOT NULL REFERENCES public.games(id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    action_type TEXT NOT NULL,
    card_played JSONB,
    target_player_id UUID REFERENCES public.profiles(id),
    details JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Enable Row Level Security
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.games ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_players ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_actions ENABLE ROW LEVEL SECURITY;

-- Profiles policies
CREATE POLICY "Public profiles are viewable by everyone"
    ON public.profiles FOR SELECT
    USING (true);

CREATE POLICY "Users can update own profile"
    ON public.profiles FOR UPDATE
    USING (auth.uid() = id);

CREATE POLICY "Users can insert own profile"
    ON public.profiles FOR INSERT
    WITH CHECK (auth.uid() = id);

-- Games policies
CREATE POLICY "Games are viewable by everyone"
    ON public.games FOR SELECT
    USING (true);

CREATE POLICY "Authenticated users can create games"
    ON public.games FOR INSERT
    WITH CHECK (auth.role() = 'authenticated');

CREATE POLICY "Players can update their games"
    ON public.games FOR UPDATE
    USING (
        EXISTS (
            SELECT 1 FROM public.game_players
            WHERE game_id = games.id
            AND player_id = auth.uid()
        )
    );

-- Game players policies
CREATE POLICY "Game players are viewable by everyone"
    ON public.game_players FOR SELECT
    USING (true);

CREATE POLICY "Players can join games"
    ON public.game_players FOR INSERT
    WITH CHECK (player_id = auth.uid());

CREATE POLICY "Players can update their own game_players record"
    ON public.game_players FOR UPDATE
    USING (player_id = auth.uid());

-- Game actions policies
CREATE POLICY "Game actions are viewable by game participants"
    ON public.game_actions FOR SELECT
    USING (
        EXISTS (
            SELECT 1 FROM public.game_players
            WHERE game_id = game_actions.game_id
            AND player_id = auth.uid()
        )
    );

CREATE POLICY "Players can insert their own actions"
    ON public.game_actions FOR INSERT
    WITH CHECK (player_id = auth.uid());

-- Create anon role
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'anon') THEN
        CREATE ROLE anon NOLOGIN;
    END IF;
END
$$;

GRANT USAGE ON SCHEMA public TO anon;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO anon;

-- Create authenticated role
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'authenticated') THEN
        CREATE ROLE authenticated NOLOGIN;
    END IF;
END
$$;

GRANT USAGE ON SCHEMA public TO authenticated;
GRANT ALL ON ALL TABLES IN SCHEMA public TO authenticated;
GRANT ALL ON ALL SEQUENCES IN SCHEMA public TO authenticated;

-- Enable realtime for game tables
CREATE PUBLICATION supabase_realtime FOR TABLE public.games, public.game_players, public.game_actions;
