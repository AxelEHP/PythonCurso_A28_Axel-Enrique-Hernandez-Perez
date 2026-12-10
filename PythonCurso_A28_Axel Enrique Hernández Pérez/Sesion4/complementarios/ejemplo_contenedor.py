"""Ejemplo independiente de dependency_injector con FakeRepo (Sesión 4).

Autor: Axel Hernandez
"""

from dependency_injector import containers, providers


class Repo:
    """Repositorio real que simula una dependencia externa."""

    def guardar(self, pedido: dict) -> None:
        """Simula el guardado en el repositorio real."""
        raise RuntimeError("No usar el repositorio real en esta prueba")


class FakeRepo:
    """Repositorio falso en memoria para pruebas."""

    def __init__(self) -> None:
        self.pedidos: list[dict] = []

    def guardar(self, pedido: dict) -> None:
        """Almacena el pedido en memoria."""
        self.pedidos.append(pedido)


class Contenedor(containers.DeclarativeContainer):
    """Contenedor de inyección de dependencias."""

    repo = providers.Singleton(Repo)


def main() -> None:
    """Ejecuta la prueba de override del contenedor."""
    c = Contenedor()
    fake = FakeRepo()
    pedido_prueba = {"total": 9000, "cliente": "Axel Hernandez"}
    with c.repo.override(providers.Object(fake)):
        c.repo().guardar(pedido_prueba)

    assert fake.pedidos == [pedido_prueba]
    print("Prueba correcta (Axel Hernandez):", fake.pedidos)


if __name__ == "__main__":
    main()
