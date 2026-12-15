package hero.infrastructure;

import hero.domain.Hero;
import hero.domain.HeroRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryHeroRepository implements HeroRepository {
    private final Map<String, Hero> heroes = new ConcurrentHashMap<>();

    @Override public void save(Hero hero) { heroes.put(hero.id(), hero); }
    @Override public Optional<Hero> findById(String id) { return Optional.ofNullable(id == null ? null : heroes.get(id)); }
}
