"""Ejercicio de inyección de dependencias con dependency-injector (Sesión 4).

Autor: Axel Hernandez
"""

from typing import Any

from dependency_injector import containers, providers


class Logger:
    """Registrador simple de mensajes informativos en consola."""

    def info(self, mgs: Any) -> None:
        """Imprime un mensaje con prefijo informativo."""
        print(f"[INFO] -- {mgs}")


class Repositorio:
    """Repositorio de persistencia simulada en consola."""

    def guardar(self, data: Any) -> None:
        """Imprime los datos recibidos simulando su almacenamiento."""
        print(f"Imprimiendo datos --- {data}")


class ServicioOrden:
    """Servicio de órdenes que coordina Logger y Repositorio inyectados."""

    def __init__(self, logger: Logger, repo: Repositorio) -> None:
        self.logger = logger
        self.repo = repo

    def procesar(self) -> None:
        """Registra el inicio del proceso y guarda la orden."""
        self.logger.info("Procesando orden...")
        self.repo.guardar("Guardando")


class Container(containers.DeclarativeContainer):
    """Contenedor declarativo para resolver Logger, Repositorio y ServicioOrden."""

    logger = providers.Singleton(Logger)
    repo = providers.Factory(Repositorio)
    service_orden = providers.Factory(ServicioOrden, repo=repo, logger=logger)


if __name__ == "__main__":
    print("=== Inyección de dependencias (Autor: Axel Hernandez) ===")
    container_inyector = Container()
    servicio_orden_inyectado = container_inyector.service_orden()
    servicio_orden_inyectado.procesar()
