package com.clipify.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name="url",indexes={@Index(name="expiry_index",columnList="expiry_time")})
@ToString(exclude={"clickAnalytics","user","pro"})
@Getter
@Setter
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
public class Url {

    @Id
    private Long urlId;

    @Column(nullable=false,columnDefinition="TEXT")
    private String longUrl;

    @Column(unique=true)
    private String shortCode;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime expiryTime;

    @Enumerated(EnumType.STRING)
    private Status status;

    private long clickCount=0L;

    boolean ProUser;

    @OneToMany(mappedBy = "url",cascade=CascadeType.ALL,orphanRemoval=true)
    @JsonIgnore
    private Set<ClickAnalytics> clickAnalytics;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="pro_id")
    @JsonIgnore
    private Pro pro;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id")
    @JsonIgnoreProperties("urls")
    private User user;
}
