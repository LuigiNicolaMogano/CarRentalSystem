package it.polito.wa2.g01.usermanagementservice.entities

import jakarta.persistence.*
import java.io.Serializable

@MappedSuperclass
abstract class EntityBase<T : Serializable> : Serializable {

    companion object {
        private const val serialVersionUID = -43869754L
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private var id: T? = null

    fun getId(): T? = id

    override fun toString(): String {
        return "@Entity ${this.javaClass.name}(id=$id)"
    }

    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (this === other) return true
        if (javaClass != other.javaClass) return false
        other as EntityBase<*>
        return id == other.id
    }

    override fun hashCode(): Int {
        return 31
    }
}
