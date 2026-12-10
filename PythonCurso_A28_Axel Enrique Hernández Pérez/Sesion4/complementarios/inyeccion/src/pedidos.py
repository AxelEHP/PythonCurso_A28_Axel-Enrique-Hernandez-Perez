"""Módulo de pedidos con contenedor de inyección de dependencias (Sesión 4).

Autor: Axel Hernandez
"""

from dependency_injector import containers, providers


class Repo:
    """Repositorio real de pedidos."""

    def guardar(self, pedido: dict) -> None:
        """Lanza error si se invoca directamente en pruebas."""
        raise RuntimeError("No usar el repositorio real en esta prueba")


class FakeRepo:
    """Doble de prueba (fake) en memoria para pedidos."""

    def __init__(self) -> None:
        self.pedidos: list[dict] = []

    def guardar(self, pedido: dict) -> None:
        """Guarda el pedido en la lista interna."""
        self.pedidos.append(pedido)

    def total_acumulado(self) -> float:
        """Calcula el monto acumulado de los pedidos almacenados."""
        return sum(float(pedido["total"]) for pedido in self.pedidos)

    def limpiar(self) -> None:
        """Vacía la lista de pedidos almacenados."""
        self.pedidos.clear()


class ServicioPedidos:
    """Servicio de negocio que depende de un repositorio inyectado."""

    def __init__(self, repo: Repo | FakeRepo) -> None:
        self.repo = repo

    def registrar_pedido(
        self,
        total: float,
        cliente: str | None = None,
    ) -> dict:
        """Valida y guarda un pedido usando el repositorio configurado."""
        if total <= 0:
            raise ValueError("El total del pedido debe ser mayor a cero.")

        pedido: dict[str, float | str] = {"total": total}
        if cliente is not None:
            cliente_limpio = cliente.strip()
            if not cliente_limpio:
                raise ValueError("El nombre del cliente no puede estar vacío.")
            pedido["cliente"] = cliente_limpio

        self.repo.guardar(pedido)
        return pedido


class Contenedor(containers.DeclarativeContainer):
    """Contenedor declarativo para resolver Repo y ServicioPedidos."""

    repo = providers.Singleton(Repo)
    servicio_pedidos = providers.Factory(ServicioPedidos, repo=repo)


if __name__ == "__main__":
    contenedor = Contenedor()
    fake = FakeRepo()
    with contenedor.repo.override(providers.Object(fake)):
        servicio = contenedor.servicio_pedidos()
        pedido = servicio.registrar_pedido(9000, cliente="Axel Hernandez")
    print("Pedido guardado en FakeRepo:", pedido)
    print("Total acumulado:", fake.total_acumulado())
